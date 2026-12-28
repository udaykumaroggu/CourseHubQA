package com.coursehub.service;

import com.coursehub.dto.Requests.*;
import com.coursehub.dto.Responses.*;
import com.coursehub.exception.*;
import com.coursehub.model.*;
import com.coursehub.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class AcademyService {
    private final StudentRepository students;
    private final InstructorRepository instructors;
    private final CourseRepository courses;
    private final EnrollmentRepository enrollments;

    public AcademyService(StudentRepository students, InstructorRepository instructors,
                          CourseRepository courses, EnrollmentRepository enrollments) {
        this.students = students;
        this.instructors = instructors;
        this.courses = courses;
        this.enrollments = enrollments;
    }

    public PageResult<PersonView> listStudents(String search, int page, int size, String sort, String direction) {
        Pageable pageable = Paging.sorted(page, size, sort, direction, Set.of("id", "name", "email"));
        return PageResult.from(students.findByNameContainingIgnoreCase(searchText(search), pageable).map(PersonView::from));
    }

    public PersonView getStudent(long id) { return PersonView.from(student(id)); }

    @Transactional
    public PersonView createStudent(PersonRequest request) {
        checkStudentEmail(request.email(), null);
        return PersonView.from(students.saveAndFlush(new Student(request.name(), request.email())));
    }

    @Transactional
    public PersonView updateStudent(long id, PersonRequest request) {
        Student current = student(id);
        checkStudentEmail(request.email(), id);
        current.update(request.name(), request.email());
        return PersonView.from(students.saveAndFlush(current));
    }

    @Transactional
    public void deleteStudent(long id) {
        Student current = student(id);
        if (enrollments.existsByStudent_Id(id)) throw new ConflictException("Remove the student's enrollments before deleting the student.");
        students.delete(current);
        students.flush();
    }

    public PageResult<PersonView> listInstructors(String search, int page, int size, String sort, String direction) {
        Pageable pageable = Paging.sorted(page, size, sort, direction, Set.of("id", "name", "email"));
        return PageResult.from(instructors.findByNameContainingIgnoreCase(searchText(search), pageable).map(PersonView::from));
    }

    public PersonView getInstructor(long id) { return PersonView.from(instructor(id)); }

    @Transactional
    public PersonView createInstructor(PersonRequest request) {
        checkInstructorEmail(request.email(), null);
        return PersonView.from(instructors.saveAndFlush(new Instructor(request.name(), request.email())));
    }

    @Transactional
    public PersonView updateInstructor(long id, PersonRequest request) {
        Instructor current = instructor(id);
        checkInstructorEmail(request.email(), id);
        current.update(request.name(), request.email());
        return PersonView.from(instructors.saveAndFlush(current));
    }

    @Transactional
    public void deleteInstructor(long id) {
        Instructor current = instructor(id);
        if (courses.existsByInstructor_Id(id)) throw new ConflictException("Reassign or delete the instructor's courses first.");
        instructors.delete(current);
        instructors.flush();
    }

    public PageResult<CourseView> listCourses(String search, Long instructorId, int page, int size,
                                               String sort, String direction) {
        Pageable pageable = Paging.sorted(page, size, sort, direction, Set.of("id", "code", "title", "capacity"));
        String term = searchText(search);
        if (instructorId != null) positiveId(instructorId);
        Page<Course> result;
        if (instructorId != null && !term.isEmpty()) {
            result = courses.findByInstructor_IdAndTitleContainingIgnoreCase(instructorId, term, pageable);
        } else if (instructorId != null) {
            result = courses.findByInstructor_Id(instructorId, pageable);
        } else if (!term.isEmpty()) {
            result = courses.findByTitleContainingIgnoreCase(term, pageable);
        } else {
            result = courses.findAll(pageable);
        }
        return PageResult.from(result.map(CourseView::from));
    }

    public CourseView getCourse(long id) { return CourseView.from(course(id)); }

    @Transactional
    public CourseView createCourse(CourseRequest request) {
        checkCourseCode(request.code(), null);
        Instructor instructor = instructor(request.instructorId());
        Course course = new Course(request.code(), request.title(), request.capacity(), instructor);
        return CourseView.from(courses.saveAndFlush(course));
    }

    @Transactional
    public CourseView updateCourse(long id, CourseRequest request) {
        Course current = lockCourse(id);
        long enrolled = enrollments.countByCourse_Id(id);
        if (!EnrollmentPolicy.canChangeCapacity(request.capacity(), enrolled)) {
            throw new ConflictException("Capacity cannot be lower than the current enrollment count (" + enrolled + ").");
        }
        checkCourseCode(request.code(), id);
        Instructor instructor = instructor(request.instructorId());
        current.update(request.code(), request.title(), request.capacity(), instructor);
        return CourseView.from(courses.saveAndFlush(current));
    }

    @Transactional
    public void deleteCourse(long id) {
        Course current = lockCourse(id);
        if (enrollments.countByCourse_Id(id) > 0) throw new ConflictException("Remove existing enrollments before deleting the course.");
        courses.delete(current);
        courses.flush();
    }

    public PageResult<AvailabilityView> availability(int page, int size) {
        return PageResult.from(courses.findAvailability(Paging.unsorted(page, size)).map(AvailabilityView::from));
    }

    public PageResult<EnrollmentView> listEnrollments(Long studentId, Long courseId, int page, int size,
                                                      String sort, String direction) {
        if (studentId != null) positiveId(studentId);
        if (courseId != null) positiveId(courseId);
        Pageable pageable = Paging.sorted(page, size, sort, direction, Set.of("id", "enrolledAt", "grade"));
        return PageResult.from(enrollments.findMatching(studentId, courseId, pageable).map(EnrollmentView::from));
    }

    public EnrollmentView getEnrollment(long id) { return EnrollmentView.from(enrollment(id)); }

    @Transactional
    public EnrollmentView enroll(EnrollmentRequest request) {
        // Always lock the course BEFORE reading its seat count or inserting a new enrollment.
        Course course = lockCourse(request.courseId());
        Student student = student(request.studentId());
        if (enrollments.existsByStudent_IdAndCourse_Id(student.getId(), course.getId())) {
            throw new ConflictException("This student is already enrolled in the course.");
        }
        long enrolled = enrollments.countByCourse_Id(course.getId());
        if (!EnrollmentPolicy.hasSeat(course.getCapacity(), enrolled)) {
            throw new ConflictException("The course is full. No enrollment was created.");
        }
        Enrollment registration = new Enrollment(student, course);
        return EnrollmentView.from(enrollments.saveAndFlush(registration));
    }

    @Transactional
    public EnrollmentView grade(long id, GradeRequest request) {
        Enrollment current = enrollment(id);
        current.recordGrade(request.grade());
        return EnrollmentView.from(enrollments.saveAndFlush(current));
    }

    @Transactional
    public void cancelEnrollment(long id) {
        Enrollment current = enrollment(id);
        // Acquire the same parent lock as new enrollments and capacity updates.
        lockCourse(current.getCourse().getId());
        enrollments.delete(current);
        enrollments.flush();
    }

    public Summary summary() {
        return new Summary(students.count(), instructors.count(), courses.count(), enrollments.count());
    }

    private Student student(long id) {
        positiveId(id);
        return students.findById(id).orElseThrow(() -> new NotFoundException("Student", id));
    }

    private Instructor instructor(long id) {
        positiveId(id);
        return instructors.findById(id).orElseThrow(() -> new NotFoundException("Instructor", id));
    }

    private Course course(long id) {
        positiveId(id);
        return courses.findById(id).orElseThrow(() -> new NotFoundException("Course", id));
    }

    private Course lockCourse(long id) {
        positiveId(id);
        return courses.findForUpdate(id).orElseThrow(() -> new NotFoundException("Course", id));
    }

    private Enrollment enrollment(long id) {
        positiveId(id);
        return enrollments.findById(id).orElseThrow(() -> new NotFoundException("Enrollment", id));
    }

    private static void positiveId(long id) {
        if (id <= 0) throw new InvalidRequestException("IDs must be positive integers.");
    }

    private static String searchText(String search) {
        String normalized = search == null ? "" : search.trim();
        if (normalized.length() > 120) throw new InvalidRequestException("Search cannot exceed 120 characters.");
        return normalized;
    }

    private void checkStudentEmail(String email, Long id) {
        students.findByEmailIgnoreCase(email.trim()).ifPresent(existing -> {
            if (!Objects.equals(existing.getId(), id)) throw new ConflictException("Student email already exists.");
        });
    }

    private void checkInstructorEmail(String email, Long id) {
        instructors.findByEmailIgnoreCase(email.trim()).ifPresent(existing -> {
            if (!Objects.equals(existing.getId(), id)) throw new ConflictException("Instructor email already exists.");
        });
    }

    private void checkCourseCode(String code, Long id) {
        courses.findByCodeIgnoreCase(code.trim()).ifPresent(existing -> {
            if (!Objects.equals(existing.getId(), id)) throw new ConflictException("Course code already exists.");
        });
    }
}

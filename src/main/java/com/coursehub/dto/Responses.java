package com.coursehub.dto;

import com.coursehub.model.*;
import com.coursehub.repository.CourseRepository;
import org.springframework.data.domain.Page;
import java.time.Instant;
import java.util.List;

public final class Responses {
    private Responses() {}

    public record PersonView(Long id, String name, String email) {
        public static PersonView from(Student s) { return new PersonView(s.getId(), s.getName(), s.getEmail()); }
        public static PersonView from(Instructor i) { return new PersonView(i.getId(), i.getName(), i.getEmail()); }
    }

    public record CourseView(Long id, String code, String title, int capacity, Long instructorId, String instructorName) {
        public static CourseView from(Course c) {
            return new CourseView(c.getId(), c.getCode(), c.getTitle(), c.getCapacity(),
                    c.getInstructor().getId(), c.getInstructor().getName());
        }
    }

    public record EnrollmentView(Long id, Long studentId, String studentName,
                                 Long courseId, String courseCode, String courseTitle,
                                 Integer grade, Instant enrolledAt) {
        public static EnrollmentView from(Enrollment e) {
            return new EnrollmentView(e.getId(), e.getStudent().getId(), e.getStudent().getName(),
                    e.getCourse().getId(), e.getCourse().getCode(), e.getCourse().getTitle(),
                    e.getGrade(), e.getEnrolledAt());
        }
    }

    public record AvailabilityView(Long courseId, String code, String title, String instructorName,
                                   int capacity, long enrolled, long available) {
        public static AvailabilityView from(CourseRepository.AvailabilityProjection p) {
            return new AvailabilityView(p.getCourseId(), p.getCode(), p.getTitle(), p.getInstructorName(),
                    p.getCapacity(), p.getEnrolled(), EnrollmentPolicy.available(p.getCapacity(), p.getEnrolled()));
        }
    }

    public record PageResult<T>(List<T> content, int page, int size, long totalElements,
                                int totalPages, boolean last) {
        public static <T> PageResult<T> from(Page<T> result) {
            return new PageResult<>(result.getContent(), result.getNumber(), result.getSize(),
                    result.getTotalElements(), result.getTotalPages(), result.isLast());
        }
    }

    public record Summary(long students, long instructors, long courses, long enrollments) {}
}

package com.coursehub.config;

import com.coursehub.model.*;
import com.coursehub.repository.*;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Component
@ConditionalOnProperty(name = "app.seed-demo", havingValue = "true", matchIfMissing = true)
public class DemoData implements ApplicationRunner {
    private final StudentRepository students;
    private final InstructorRepository instructors;
    private final CourseRepository courses;
    private final EnrollmentRepository enrollments;

    public DemoData(StudentRepository students, InstructorRepository instructors,
                    CourseRepository courses, EnrollmentRepository enrollments) {
        this.students = students;
        this.instructors = instructors;
        this.courses = courses;
        this.enrollments = enrollments;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (students.count() + instructors.count() + courses.count() + enrollments.count() != 0) return;

        Instructor java = new Instructor("Ananya Rao", "ananya@example.com");
        Instructor database = new Instructor("Rahul Verma", "rahul@example.com");
        Instructor web = new Instructor("Meera Das", "meera@example.com");
        instructors.saveAllAndFlush(List.of(java, database, web));

        Student s1 = new Student("Priya Sharma", "priya@example.com");
        Student s2 = new Student("Arjun Reddy", "arjun@example.com");
        Student s3 = new Student("Kavya Singh", "kavya@example.com");
        Student s4 = new Student("Vikram Nair", "vikram@example.com");
        students.saveAllAndFlush(List.of(s1, s2, s3, s4));

        Course c1 = new Course("JAVA-101", "Java Programming", 3, java);
        Course c2 = new Course("DB-201", "Database Systems", 2, database);
        Course c3 = new Course("WEB-110", "Web Development", 4, web);
        courses.saveAllAndFlush(List.of(c1, c2, c3));

        Enrollment e1 = new Enrollment(s1, c1);
        e1.recordGrade(88);
        Enrollment e2 = new Enrollment(s2, c1);
        Enrollment e3 = new Enrollment(s1, c2);
        e3.recordGrade(92);
        Enrollment e4 = new Enrollment(s3, c2);
        Enrollment e5 = new Enrollment(s4, c3);
        enrollments.saveAllAndFlush(List.of(e1, e2, e3, e4, e5));
    }
}

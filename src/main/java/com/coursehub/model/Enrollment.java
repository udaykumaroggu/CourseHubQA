package com.coursehub.model;

import jakarta.persistence.*;
import org.hibernate.annotations.Check;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "enrollments",
       uniqueConstraints = @UniqueConstraint(name = "uk_enrollment_student_course", columnNames = {"student_id", "course_id"}),
       indexes = @Index(name = "idx_enrollment_course", columnList = "course_id"))
@Check(constraints = "grade is null or (grade between 0 and 100)")
public class Enrollment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    // The association entity resolves the Student <-> Course many-to-many relationship.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false, foreignKey = @ForeignKey(name = "fk_enrollment_student"))
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false, foreignKey = @ForeignKey(name = "fk_enrollment_course"))
    private Course course;

    @Column(name = "enrolled_at", nullable = false, updatable = false)
    private Instant enrolledAt;

    // Null means that the student has not received a grade yet.
    private Integer grade;

    protected Enrollment() {}

    public Enrollment(Student student, Course course) {
        this.student = Objects.requireNonNull(student);
        this.course = Objects.requireNonNull(course);
    }

    public void recordGrade(int grade) {
        if (!EnrollmentPolicy.validGrade(grade)) {
            throw new IllegalArgumentException("Grade must be between 0 and 100.");
        }
        this.grade = grade;
    }

    @PrePersist
    void setCreatedTime() {
        enrolledAt = Instant.now();
    }

    public Long getId() { return id; }
    public Student getStudent() { return student; }
    public Course getCourse() { return course; }
    public Instant getEnrolledAt() { return enrolledAt; }
    public Integer getGrade() { return grade; }
}

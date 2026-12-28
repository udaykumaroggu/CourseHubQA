package com.coursehub.model;

import jakarta.persistence.*;
import org.hibernate.annotations.Check;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Entity
@Table(name = "courses", uniqueConstraints = @UniqueConstraint(name = "uk_course_code", columnNames = "code"),
       indexes = {
           @Index(name = "idx_course_instructor", columnList = "instructor_id"),
           @Index(name = "idx_course_title", columnList = "title")
       })
@Check(constraints = "capacity between 1 and 500")
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @Column(nullable = false, length = 20)
    private String code;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(nullable = false)
    private int capacity;

    // Owning side: instructor_id is stored in the courses table.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "instructor_id", nullable = false,
                foreignKey = @ForeignKey(name = "fk_course_instructor"))
    private Instructor instructor;

    @OneToMany(mappedBy = "course", fetch = FetchType.LAZY)
    private List<Enrollment> enrollments = new ArrayList<>();

    protected Course() {}

    public Course(String code, String title, int capacity, Instructor instructor) {
        update(code, title, capacity, instructor);
    }

    public void update(String code, String title, int capacity, Instructor instructor) {
        if (!EnrollmentPolicy.validCapacity(capacity)) {
            throw new IllegalArgumentException("Capacity must be between 1 and 500.");
        }
        String normalizedCode = code == null ? "" : code.trim();
        String normalizedTitle = title == null ? "" : title.trim();
        if (!normalizedCode.matches("[A-Za-z0-9-]{3,20}")) throw new IllegalArgumentException("Invalid course code.");
        if (normalizedTitle.length() < 3 || normalizedTitle.length() > 120) throw new IllegalArgumentException("Invalid course title.");
        Instructor assignedInstructor = Objects.requireNonNull(instructor, "Instructor is required.");
        this.code = normalizedCode.toUpperCase(Locale.ROOT);
        this.title = normalizedTitle;
        this.capacity = capacity;
        this.instructor = assignedInstructor;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getTitle() { return title; }
    public int getCapacity() { return capacity; }
    public Instructor getInstructor() { return instructor; }
}

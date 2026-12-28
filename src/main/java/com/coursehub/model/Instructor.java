package com.coursehub.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Entity
@Table(name = "instructors", uniqueConstraints = @UniqueConstraint(name = "uk_instructor_email", columnNames = "email"),
       indexes = @Index(name = "idx_instructor_name", columnList = "name"))
public class Instructor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 180)
    private String email;

    @OneToMany(mappedBy = "instructor", fetch = FetchType.LAZY)
    private List<Course> courses = new ArrayList<>();

    protected Instructor() {}

    public Instructor(String name, String email) {
        update(name, email);
    }

    public void update(String name, String email) {
        this.name = name.trim();
        this.email = email.trim().toLowerCase(Locale.ROOT);
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
}

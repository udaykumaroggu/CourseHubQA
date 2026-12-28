package com.coursehub.repository;

import com.coursehub.model.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    // Spring Data derives the SQL from the method name.
    Page<Student> findByNameContainingIgnoreCase(String name, Pageable pageable);
    Optional<Student> findByEmailIgnoreCase(String email);
}

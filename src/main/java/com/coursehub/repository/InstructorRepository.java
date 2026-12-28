package com.coursehub.repository;

import com.coursehub.model.Instructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface InstructorRepository extends JpaRepository<Instructor, Long> {
    Page<Instructor> findByNameContainingIgnoreCase(String name, Pageable pageable);
    Optional<Instructor> findByEmailIgnoreCase(String email);
}

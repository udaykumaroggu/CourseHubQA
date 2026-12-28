package com.coursehub.repository;

import com.coursehub.model.Enrollment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    boolean existsByStudent_IdAndCourse_Id(Long studentId, Long courseId);
    boolean existsByStudent_Id(Long studentId);
    long countByCourse_Id(Long courseId);

    @Override
    @EntityGraph(attributePaths = {"student", "course"})
    Optional<Enrollment> findById(Long id);

    @EntityGraph(attributePaths = {"student", "course"})
    @Query(value = """
            select e from Enrollment e
            where (:studentId is null or e.student.id = :studentId)
              and (:courseId is null or e.course.id = :courseId)
            """,
            countQuery = """
            select count(e) from Enrollment e
            where (:studentId is null or e.student.id = :studentId)
              and (:courseId is null or e.course.id = :courseId)
            """)
    Page<Enrollment> findMatching(@Param("studentId") Long studentId,
                                  @Param("courseId") Long courseId,
                                  Pageable pageable);
}

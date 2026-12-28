package com.coursehub.repository;

import com.coursehub.model.Course;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {
    @Override
    @EntityGraph(attributePaths = "instructor")
    Page<Course> findAll(Pageable pageable);

    @Override
    @EntityGraph(attributePaths = "instructor")
    Optional<Course> findById(Long id);

    @EntityGraph(attributePaths = "instructor")
    Page<Course> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    @EntityGraph(attributePaths = "instructor")
    Page<Course> findByInstructor_Id(Long instructorId, Pageable pageable);

    @EntityGraph(attributePaths = "instructor")
    Page<Course> findByInstructor_IdAndTitleContainingIgnoreCase(Long instructorId, String title, Pageable pageable);

    Optional<Course> findByCodeIgnoreCase(String code);
    boolean existsByInstructor_Id(Long instructorId);

    // All seat-changing transactions acquire this lock before checking enrollment count.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Course c where c.id = :id")
    Optional<Course> findForUpdate(@Param("id") Long id);

    interface AvailabilityProjection {
        Long getCourseId();
        String getCode();
        String getTitle();
        String getInstructorName();
        Integer getCapacity();
        Long getEnrolled();
    }

    // A custom JPQL aggregate projection: one content query, rather than a count per course.
    @Query(value = """
            select c.id as courseId, c.code as code, c.title as title,
                   i.name as instructorName, c.capacity as capacity, count(e.id) as enrolled
            from Course c join c.instructor i left join c.enrollments e
            group by c.id, c.code, c.title, i.name, c.capacity
            order by c.title, c.id
            """,
            countQuery = "select count(c) from Course c")
    Page<AvailabilityProjection> findAvailability(Pageable pageable);
}

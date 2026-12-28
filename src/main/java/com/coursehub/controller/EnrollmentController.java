package com.coursehub.controller;

import com.coursehub.dto.Requests.*;
import com.coursehub.dto.Responses.*;
import com.coursehub.service.AcademyService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {
    private final AcademyService service;

    public EnrollmentController(AcademyService service) { this.service = service; }

    @GetMapping
    public PageResult<EnrollmentView> list(
            @RequestParam(name = "studentId", required = false) Long studentId,
            @RequestParam(name = "courseId", required = false) Long courseId,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "sort", defaultValue = "enrolledAt") String sort,
            @RequestParam(name = "direction", defaultValue = "desc") String direction) {
        return service.listEnrollments(studentId, courseId, page, size, sort, direction);
    }

    @GetMapping("/{id}")
    public EnrollmentView get(@PathVariable("id") long id) { return service.getEnrollment(id); }

    @PostMapping
    public ResponseEntity<EnrollmentView> create(@Valid @RequestBody EnrollmentRequest request) {
        EnrollmentView result = service.enroll(request);
        return ResponseEntity.created(URI.create("/api/enrollments/" + result.id())).body(result);
    }

    @PatchMapping("/{id}/grade")
    public EnrollmentView recordGrade(@PathVariable("id") long id, @Valid @RequestBody GradeRequest request) {
        return service.grade(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancel(@PathVariable("id") long id) {
        service.cancelEnrollment(id);
        return ResponseEntity.noContent().build();
    }
}

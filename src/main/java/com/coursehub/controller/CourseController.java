package com.coursehub.controller;

import com.coursehub.dto.Requests.CourseRequest;
import com.coursehub.dto.Responses.*;
import com.coursehub.service.AcademyService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;

@RestController
@RequestMapping("/api/courses")
public class CourseController {
    private final AcademyService service;

    public CourseController(AcademyService service) { this.service = service; }

    @GetMapping
    public PageResult<CourseView> list(
            @RequestParam(name = "search", defaultValue = "") String search,
            @RequestParam(name = "instructorId", required = false) Long instructorId,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "sort", defaultValue = "title") String sort,
            @RequestParam(name = "direction", defaultValue = "asc") String direction) {
        return service.listCourses(search, instructorId, page, size, sort, direction);
    }

    @GetMapping("/{id}")
    public CourseView get(@PathVariable("id") long id) { return service.getCourse(id); }

    @PostMapping
    public ResponseEntity<CourseView> create(@Valid @RequestBody CourseRequest request) {
        CourseView result = service.createCourse(request);
        return ResponseEntity.created(URI.create("/api/courses/" + result.id())).body(result);
    }

    @PutMapping("/{id}")
    public CourseView update(@PathVariable("id") long id, @Valid @RequestBody CourseRequest request) {
        return service.updateCourse(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") long id) {
        service.deleteCourse(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/availability")
    public PageResult<AvailabilityView> availability(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size) {
        return service.availability(page, size);
    }
}

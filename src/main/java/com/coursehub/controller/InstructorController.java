package com.coursehub.controller;

import com.coursehub.dto.Requests.PersonRequest;
import com.coursehub.dto.Responses.PersonView;
import com.coursehub.dto.Responses.PageResult;
import com.coursehub.service.AcademyService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/instructors")
public class InstructorController {
    private final AcademyService service;

    public InstructorController(AcademyService service) { this.service = service; }

    @GetMapping
    public PageResult<PersonView> list(
            @RequestParam(name = "search", defaultValue = "") String search,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "sort", defaultValue = "name") String sort,
            @RequestParam(name = "direction", defaultValue = "asc") String direction) {
        return service.listInstructors(search, page, size, sort, direction);
    }

    @GetMapping("/{id}")
    public PersonView get(@PathVariable("id") long id) { return service.getInstructor(id); }

    @PostMapping
    public ResponseEntity<PersonView> create(@Valid @RequestBody PersonRequest request) {
        PersonView created = service.createInstructor(request);
        return ResponseEntity.created(URI.create("/api/instructors/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public PersonView update(@PathVariable("id") long id, @Valid @RequestBody PersonRequest request) {
        return service.updateInstructor(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") long id) {
        service.deleteInstructor(id);
        return ResponseEntity.noContent().build();
    }
}

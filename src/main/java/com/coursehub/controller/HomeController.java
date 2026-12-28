package com.coursehub.controller;

import com.coursehub.dto.Responses.Summary;
import com.coursehub.service.AcademyService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.core.Authentication;

@RestController
public class HomeController {
    private final AcademyService service;

    public HomeController(AcademyService service) { this.service = service; }

    @GetMapping("/api/info")
    public Map<String, Object> home() {
        return Map.of("application", "CourseHub", "status", "running", "description", "Course enrollment management REST API",
                "endpoints", Map.of("students", "/api/students", "instructors", "/api/instructors",
                        "courses", "/api/courses", "enrollments", "/api/enrollments",
                        "availability", "/api/courses/availability", "summary", "/api/summary"));
    }

    @GetMapping("/api/summary")
    public Summary summary() { return service.summary(); }

    @GetMapping("/api/session")
    public Map<String, String> session(Authentication user, CsrfToken csrf) {
        String role = user.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")) ? "ADMIN" : "REGISTRAR";
        return Map.of("username", user.getName(), "role", role, "csrfHeader", csrf.getHeaderName(), "csrfToken", csrf.getToken());
    }

    @GetMapping("/api/health")
    public Map<String, String> health() { return Map.of("status", "UP"); }
}

package com.coursehub.dto;

import jakarta.validation.constraints.*;

public final class Requests {
    private Requests() {}

    public record PersonRequest(
            @NotBlank @Size(min = 2, max = 100) String name,
            @NotBlank @Email @Size(max = 180) String email
    ) {
        public PersonRequest {
            if (name != null) name = name.trim();
            if (email != null) email = email.trim();
        }
    }

    public record CourseRequest(
            @NotBlank @Pattern(regexp = "[A-Za-z0-9-]{3,20}", message = "Use 3–20 letters, numbers or hyphens") String code,
            @NotBlank @Size(min = 3, max = 120) String title,
            @NotNull @Min(1) @Max(500) Integer capacity,
            @NotNull @Positive Long instructorId
    ) {
        public CourseRequest {
            if (code != null) code = code.trim();
            if (title != null) title = title.trim();
        }
    }

    public record EnrollmentRequest(@NotNull @Positive Long studentId, @NotNull @Positive Long courseId) {}
    public record GradeRequest(@NotNull @Min(0) @Max(100) Integer grade) {}
}

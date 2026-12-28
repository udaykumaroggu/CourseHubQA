package com.coursehub;

import com.coursehub.dto.Requests.*;
import com.coursehub.repository.*;
import com.coursehub.service.AcademyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:coursehub-security;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop", "app.seed-demo=false",
    "app.security.admin-password=TestAdminPassword123!", "app.security.registrar-password=TestRegistrarPassword123!"
})
@AutoConfigureMockMvc
class SecurityAndValidationTest {
    static final String ADMIN = "TestAdminPassword123!";
    static final String REGISTRAR = "TestRegistrarPassword123!";
    @Autowired MockMvc mvc;
    @Autowired AcademyService service;
    @Autowired StudentRepository students;
    @Autowired InstructorRepository instructors;
    @Autowired CourseRepository courses;
    @Autowired EnrollmentRepository enrollments;
    @Autowired PasswordEncoder encoder;
    @Autowired UserDetailsService users;

    @BeforeEach void reset() {
        enrollments.deleteAllInBatch(); courses.deleteAllInBatch();
        students.deleteAllInBatch(); instructors.deleteAllInBatch();
    }

    @Test void publicHealthAndProtectedApi() throws Exception {
        mvc.perform(get("/api/health")).andExpect(status().isOk());
        mvc.perform(get("/api/summary")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/summary").with(httpBasic("admin", "wrong-password"))).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/summary").with(httpBasic("registrar", REGISTRAR))).andExpect(status().isOk());
    }

    @Test void passwordsAreHashed() {
        String hash = users.loadUserByUsername("admin").getPassword();
        assertNotEquals(ADMIN, hash);
        assertTrue(encoder.matches(ADMIN, hash));
        assertFalse(encoder.matches("not-correct", hash));
    }

    @Test void administratorCanCreateAndRegistrarCannot() throws Exception {
        String body = "{\"name\":\"Student One\",\"email\":\"student@example.com\"}";
        mvc.perform(post("/api/students").with(httpBasic("registrar", REGISTRAR)).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isForbidden());
        assertEquals(0, students.count());
        mvc.perform(post("/api/students").with(httpBasic("admin", ADMIN)).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isCreated());
        assertEquals(1, students.count());
    }

    @Test void missingCsrfRejectsMutation() throws Exception {
        mvc.perform(post("/api/students").with(httpBasic("admin", ADMIN))
                .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Test User\",\"email\":\"test@example.com\"}"))
                .andExpect(status().isForbidden());
        assertEquals(0, students.count());
    }

    @Test void registrarCanEnrollButCannotGrade() throws Exception {
        long instructor = service.createInstructor(new PersonRequest("Sample Teacher", "teacher@example.com")).id();
        long student = service.createStudent(new PersonRequest("Sample Student", "student@example.com")).id();
        long course = service.createCourse(new CourseRequest("JAVA-101", "Java Basics", 2, instructor)).id();
        mvc.perform(post("/api/enrollments").with(httpBasic("registrar", REGISTRAR)).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"studentId\":"+student+",\"courseId\":"+course+"}"))
                .andExpect(status().isCreated());
        long enrollment = enrollments.findAll().get(0).getId();
        mvc.perform(patch("/api/enrollments/{id}/grade", enrollment).with(httpBasic("registrar", REGISTRAR)).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"grade\":80}")).andExpect(status().isForbidden());
        assertNull(service.getEnrollment(enrollment).grade());
        mvc.perform(patch("/api/enrollments/{id}/grade", enrollment).with(httpBasic("admin", ADMIN)).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"grade\":100}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.grade").value(100));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{\"name\":\"Test User\",\"email\":\"a@example.com\",\"extra\":true}",
        "{\"name\":\"Test User\",\"email\":\"a@example.com\"} {}"})
    void invalidJsonRejected(String body) throws Exception {
        mvc.perform(post("/api/students").with(httpBasic("admin", ADMIN)).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isBadRequest());
        assertEquals(0, students.count());
    }

    @Test void fractionalGradeRejectedWithoutChange() throws Exception {
        long teacher = service.createInstructor(new PersonRequest("Sample Teacher", "teacher@example.com")).id();
        long student = service.createStudent(new PersonRequest("Sample Student", "student@example.com")).id();
        long course = service.createCourse(new CourseRequest("JAVA-101", "Java Basics", 2, teacher)).id();
        long enrollment = service.enroll(new EnrollmentRequest(student, course)).id();
        mvc.perform(patch("/api/enrollments/{id}/grade", enrollment).with(httpBasic("admin", ADMIN)).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"grade\":89.9}")).andExpect(status().isBadRequest());
        assertNull(service.getEnrollment(enrollment).grade());
    }

    @Test void roleSessionReturnsCsrf() throws Exception {
        mvc.perform(get("/api/session").with(httpBasic("registrar", REGISTRAR)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.role").value("REGISTRAR"))
                .andExpect(jsonPath("$.csrfToken").isNotEmpty());
    }
}

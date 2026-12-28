package com.coursehub;

import com.coursehub.dto.Requests.*;
import com.coursehub.exception.ConflictException;
import com.coursehub.repository.*;
import com.coursehub.service.AcademyService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;
import org.springframework.security.test.context.support.WithMockUser;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:coursehub-tests;DB_CLOSE_DELAY=-1;LOCK_TIMEOUT=10000",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.generate_statistics=true",
        "logging.level.org.hibernate.engine.internal.StatisticalLoggingSessionEventListener=OFF",
        "app.seed-demo=false",
        "app.security.admin-password=TestAdminPassword123!",
        "app.security.registrar-password=TestRegistrarPassword123!"
})
@AutoConfigureMockMvc
@WithMockUser(roles = "ADMIN")
class CourseHubIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired AcademyService service;
    @Autowired StudentRepository students;
    @Autowired InstructorRepository instructors;
    @Autowired CourseRepository courses;
    @Autowired EnrollmentRepository enrollments;
    @Autowired EntityManagerFactory entityManagerFactory;

    @BeforeEach
    void reset() {
        enrollments.deleteAllInBatch();
        courses.deleteAllInBatch();
        students.deleteAllInBatch();
        instructors.deleteAllInBatch();
    }

    private long createPerson(String resource, String name, String email) throws Exception {
        String response = mvc.perform(post("/api/" + resource).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(new PersonRequest(name, email))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andReturn().getResponse().getContentAsString();
        return mapper.readTree(response).get("id").asLong();
    }

    private long createCourse(String code, String title, int capacity, long instructorId) throws Exception {
        String response = mvc.perform(post("/api/courses").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(new CourseRequest(code, title, capacity, instructorId))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.instructorId").value((int) instructorId))
                .andReturn().getResponse().getContentAsString();
        return mapper.readTree(response).get("id").asLong();
    }

    private long enroll(long studentId, long courseId) throws Exception {
        String response = mvc.perform(post("/api/enrollments").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(new EnrollmentRequest(studentId, courseId))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentId").value((int) studentId))
                .andReturn().getResponse().getContentAsString();
        return mapper.readTree(response).get("id").asLong();
    }

    @Test
    void masterDataCrudAndDerivedQueries() throws Exception {
        long studentId = createPerson("students", "Asha Reddy", "ASHA@example.com");
        long instructorId = createPerson("instructors", "Dev Kumar", "dev@example.com");
        long courseId = createCourse("JAVA-101", "Java Programming", 3, instructorId);

        mvc.perform(get("/api/students").param("search", "ASHA"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].email").value("asha@example.com"));
        mvc.perform(put("/api/students/{id}", studentId).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(new PersonRequest("Asha Updated", "asha@example.com"))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Asha Updated"));
        mvc.perform(put("/api/instructors/{id}", instructorId).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(new PersonRequest("Dev Updated", "dev@example.com"))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Dev Updated"));
        mvc.perform(get("/api/courses").param("instructorId", String.valueOf(instructorId)).param("search", "java"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].instructorName").value("Dev Updated"));
        mvc.perform(put("/api/courses/{id}", courseId).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(new CourseRequest("JAVA-101", "Advanced Java", 4, instructorId))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.capacity").value(4));
        mvc.perform(delete("/api/instructors/{id}", instructorId).with(csrf())).andExpect(status().isConflict());
        mvc.perform(delete("/api/courses/{id}", courseId).with(csrf())).andExpect(status().isNoContent());
        mvc.perform(delete("/api/instructors/{id}", instructorId).with(csrf())).andExpect(status().isNoContent());
        mvc.perform(delete("/api/students/{id}", studentId).with(csrf())).andExpect(status().isNoContent());
        mvc.perform(get("/api/students/{id}", studentId)).andExpect(status().isNotFound());
    }

    @Test
    void enrollmentConflictRollbackGradeCancellationAndAvailability() throws Exception {
        long first = createPerson("students", "Asha Reddy", "asha@example.com");
        long second = createPerson("students", "Vikram Rao", "vikram@example.com");
        long instructorId = createPerson("instructors", "Dev Kumar", "dev@example.com");
        long courseId = createCourse("DB-101", "Database Systems", 1, instructorId);
        long enrollmentId = enroll(first, courseId);
        mvc.perform(post("/api/enrollments").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(new EnrollmentRequest(first, courseId))))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/enrollments").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(new EnrollmentRequest(second, courseId))))
                .andExpect(status().isConflict());
        assertEquals(1, enrollments.countByCourse_Id(courseId));
        mvc.perform(get("/api/courses/availability"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].enrolled").value(1))
                .andExpect(jsonPath("$.content[0].available").value(0));
        mvc.perform(patch("/api/enrollments/{id}/grade", enrollmentId).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\":92}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.grade").value(92));
        mvc.perform(get("/api/enrollments").param("studentId", String.valueOf(first)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].courseTitle").value("Database Systems"));
        mvc.perform(delete("/api/students/{id}", first).with(csrf())).andExpect(status().isConflict());
        mvc.perform(delete("/api/courses/{id}", courseId).with(csrf())).andExpect(status().isConflict());
        mvc.perform(delete("/api/enrollments/{id}", enrollmentId).with(csrf())).andExpect(status().isNoContent());
        assertEquals(0, enrollments.countByCourse_Id(courseId));
        enroll(second, courseId);
        assertEquals(1, enrollments.countByCourse_Id(courseId));
    }

    @Test
    void capacityCannotBeReducedBelowExistingEnrollments() {
        long instructorId = service.createInstructor(new PersonRequest("Test Instructor", "teacher@example.com")).id();
        long first = service.createStudent(new PersonRequest("Student One", "first@example.com")).id();
        long second = service.createStudent(new PersonRequest("Student Two", "second@example.com")).id();
        long courseId = service.createCourse(new CourseRequest("CS-101", "Computer Science", 2, instructorId)).id();
        service.enroll(new EnrollmentRequest(first, courseId));
        service.enroll(new EnrollmentRequest(second, courseId));
        assertThrows(ConflictException.class, () -> service.updateCourse(courseId,
                new CourseRequest("CS-101", "Computer Science", 1, instructorId)));
        assertEquals(2, service.getCourse(courseId).capacity());
        assertEquals(2, enrollments.countByCourse_Id(courseId));
    }

    @Test
    void paginatedRelationshipQueriesAndProjectionAvoidPerRowQueries() throws Exception {
        for (int i = 1; i <= 3; i++) {
            long instructor = service.createInstructor(new PersonRequest("Teacher " + i, "teacher" + i + "@example.com")).id();
            long student = service.createStudent(new PersonRequest("Learner " + i, "learner" + i + "@example.com")).id();
            long course = service.createCourse(new CourseRequest("TEST-" + i, "Course " + i, 5, instructor)).id();
            service.enroll(new EnrollmentRequest(student, course));
        }

        var statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.clear();
        var result = service.listCourses("", null, 0, 2, "title", "desc");
        assertEquals("Course 3", result.content().get(0).title());
        assertEquals(3, result.totalElements());
        assertTrue(statistics.getPrepareStatementCount() <= 2, "Course page should use content and count queries only");

        statistics.clear();
        var registrations = service.listEnrollments(null, null, 0, 2, "id", "asc");
        assertEquals(3, registrations.totalElements());
        assertTrue(statistics.getPrepareStatementCount() <= 2, "Enrollment page should fetch linked data without N+1 queries");

        statistics.clear();
        var report = service.availability(0, 2);
        assertEquals(3, report.totalElements());
        assertEquals(4, report.content().get(0).available());
        assertTrue(statistics.getPrepareStatementCount() <= 2, "Report should use grouped content and count queries");

        mvc.perform(get("/api/courses").param("page", "1").param("size", "2").param("sort", "title").param("direction", "desc"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].title").value("Course 1"));
    }

    @Test
    void validationAndErrorHandling() throws Exception {
        mvc.perform(post("/api/students").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"email\":\"invalid\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors.name").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists());
        createPerson("students", "Test Person", "test@example.com");
        mvc.perform(post("/api/students").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Duplicate\",\"email\":\"TEST@example.com\"}"))
                .andExpect(status().isConflict());
        mvc.perform(get("/api/courses").param("sort", "fakeField")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/courses").param("size", "0")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/students/999999")).andExpect(status().isNotFound());
        mvc.perform(post("/api/enrollments").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":1,\"courseId\":99999998}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void concurrentRequestsCannotOversellLastSeat() throws Exception {
        long instructor = service.createInstructor(new PersonRequest("Teacher", "teacher@example.com")).id();
        long studentA = service.createStudent(new PersonRequest("Learner A", "a@example.com")).id();
        long studentB = service.createStudent(new PersonRequest("Learner B", "b@example.com")).id();
        long course = service.createCourse(new CourseRequest("ONE-1", "One Seat", 1, instructor)).id();
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2), go = new CountDownLatch(1);
        try {
            Callable<Boolean> a = competitor(studentA, course, ready, go);
            Callable<Boolean> b = competitor(studentB, course, ready, go);
            Future<Boolean> first = executor.submit(a);
            Future<Boolean> second = executor.submit(b);
            assertTrue(ready.await(5, TimeUnit.SECONDS));
            go.countDown();
            int successes = (first.get(20, TimeUnit.SECONDS) ? 1 : 0) + (second.get(20, TimeUnit.SECONDS) ? 1 : 0);
            assertEquals(1, successes);
            assertEquals(1, enrollments.countByCourse_Id(course));
        } finally {
            go.countDown();
            executor.shutdownNow();
        }
    }

    private Callable<Boolean> competitor(long student, long course, CountDownLatch ready, CountDownLatch go) {
        return () -> {
            ready.countDown();
            if (!go.await(10, TimeUnit.SECONDS)) throw new TimeoutException("Concurrent test start timed out");
            try {
                service.enroll(new EnrollmentRequest(student, course));
                return true;
            } catch (ConflictException expected) {
                return false;
            }
        };
    }
}

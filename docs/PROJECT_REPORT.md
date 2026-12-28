# CourseHub QA — Project report

## Problem statement
Academic staff need a reliable system for maintaining learners, instructors, courses and enrollments. Duplicate enrollment, excess seats, invalid grades and unauthorized edits undermine data integrity.

## Solution
The previous CourseHub application is independently extended for testing and validation. A Java Spring Boot REST backend is structured into controller, service, repository, domain and DTO layers. A responsive vanilla JavaScript dashboard consumes the REST APIs. The relational H2 database is persisted through JPA/Hibernate.

## Data model
Instructor (1) -> Course (many); Student (1) -> Enrollment (many); Course (1) -> Enrollment (many). Enrollment resolves the many-to-many relation and holds a nullable grade and enrollment timestamp. Unique codes/emails and the composite student/course constraint maintain uniqueness. Foreign keys preserve references. A pessimistic lock serializes seat operations and optimistic versioning detects competing updates.

## QA implementation
JUnit 5 unit, service and integration coverage, MockMvc API/authorization tests, Node frontend tests, JaCoCo configuration and Postman collection. Seat limit regression is independently reproduced and fixed. Other code-review findings and their proposed regression coverage are recorded in DEFECT_LOG.md.

## Results and limitations
13/13 independent Java policy checks passed after correction; 8/8 frontend helper tests passed. Full Spring Boot/Maven tests, browser smoke, live Postman, and coverage are pending execution on a machine with dependencies. No false claim of full suite success. See VALIDATION.md and actual evidence logs.

## Conclusion
The project demonstrates systematic validation, defect reproduction, correction, test automation, role-based access and documented handover. The full integration run is the final acceptance step.

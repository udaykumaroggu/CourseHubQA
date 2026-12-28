# Test plan — CourseHub QA

## Objective
Evaluate and improve the existing CourseHub enrollment application. Ensure registrar actions, admin actions, input boundaries, academic relationships, and transaction behavior are correct.

## Test scope and approach
- **Unit**: independent EnrollmentPolicy and Course entity state, no mocked domain classes.
- **Service/database integration**: real AcademyService with Spring/H2; check capacity, unique registration, optimistic/pessimistic concurrency, read-only queries, and persistence.
- **API**: MockMvc exercises routing, validation, response statuses/DTOs, security and CSRF. Test normal, boundary, invalid and authorization cases.
- **Frontend**: Node tests exercise helpers and simulated fetch responses. Manual browser smoke test: sign in as both roles; create instructor/student/course, enroll, grade as admin, cancel, search, page, refresh and sign out. Repeat at small viewport width.
- **Postman**: sequential 37-request collection with admin/registrar and CSRF.
- **CI**: JDK 21 and 25 Maven verify plus Node tests; test report artifacts.

## Entry and exit criteria
JDK 17+ and Maven 3.9+, network initially for dependencies, Node.js 20+; test database in memory. Exit requires all suites passing, no unresolved critical defects, and review of Surefire and JaCoCo. The prepared suite must still be run with Maven; do not assert a pass based on the source-only checks.

## Test data
Example-only learners and instructors in isolated databases. One-seat course for overlap/duplicate tests. Invalid capacities 0/501, grade -1/101/89.9, empty names, bad email, pagination 0 and missing IDs. Runtime credentials are provided locally. Test fixture passwords are isolated to tests.

## Risk and limitations
H2 tests are not a substitute for production database load tests. Test filters and frontend role rendering are not server security controls; server authorization is authoritative. Review live Postman and browser output locally.

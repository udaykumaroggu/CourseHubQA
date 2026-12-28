# Validation record

## Executed locally
- Compiled the actual EnrollmentPolicy.java and PolicyProbe.java using the JDK 21 compiler module. Baseline 11 passed / 2 failed. After correcting invalid capacity logic, 13 passed / 0 failed.
- Ran Node.js built-in test runner: 8 passed / 0 failed.
- Parsed Java syntax with Java compiler syntax tree parser (not type-check/build).
- Checked JavaScript module syntax; parsed POM XML, app/CI YAML, 37-request Postman JSON and 52-row test case CSV.

See evidence files for actual outputs.

## Not executed
The environment has no Maven executable or Spring Boot/H2 dependency cache, so dependency resolution, full compilation, 31 JUnit invocations, Spring/H2 integration, security tests, concurrent transaction test, browser UI, JaCoCo coverage, and live Postman run have not been executed. Java 25 runtime was not available here. The POM uses updated Mockito/Byte Buddy/JaCoCo and the tests avoid concrete-class mocking. Run test-backend.bat and inspect the actual Surefire report before submission.

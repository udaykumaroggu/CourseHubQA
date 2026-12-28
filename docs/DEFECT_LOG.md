# Defect log

| ID | Severity | Reproduction / observed issue | Correction | Verification |
|---|---|---|---|---|
| CH-01 | Medium | EnrollmentPolicy.hasSeat(501, 0) and hasSeat(Integer.MAX_VALUE,0) returned true despite maximum capacity 500. | Call validCapacity(capacity) before checking seats. | Reproduced with compiled Java probe; 2 failed before, both now pass. |
| CH-02 | Medium | Source inspection: Course.update assigned code/title/capacity before checking instructor, allowing partial mutation with null instructor; also accepted blank code/title through non-HTTP callers. | Validate code/title/instructor first, then assign all fields. | JUnit regression added; full suite pending. |
| CH-03 | Medium | Risk: Jackson's default numeric coercion can accept fractional grades as integers and ignore unknown fields. | Disable float-to-int, enable rejection of unknown fields and trailing tokens. | API regression tests prepared; live reproduction/test pending. |
| CH-04 | High (feature gap) | Original application exposed all operations without authentication and role authorization. | Add session login, BCrypt, role gates, API 401/403 responses, CSRF. | Security integration tests prepared; execution pending. |

Evidence: docs/evidence/policy-before.txt and policy-after.txt. CH-01 is the reproduced runtime defect; CH-02 through CH-04 are code-review findings, and final runtime verification is pending.

import com.coursehub.model.EnrollmentPolicy;

public class PolicyProbe {
    private static int passed, failed;
    private static void check(String name, boolean condition) {
        System.out.println((condition ? "PASS " : "FAIL ") + name);
        if (condition) passed++; else failed++;
    }
    public static void main(String[] args) {
        check("one remaining seat", EnrollmentPolicy.hasSeat(3, 2));
        check("full course", !EnrollmentPolicy.hasSeat(3, 3));
        check("negative count", !EnrollmentPolicy.hasSeat(3, -1));
        check("zero capacity", !EnrollmentPolicy.hasSeat(0, 0));
        check("capacity 500 allowed", EnrollmentPolicy.hasSeat(500, 499));
        check("invalid capacity 501 rejected", !EnrollmentPolicy.hasSeat(501, 0));
        check("integer overflow edge capacity rejected", !EnrollmentPolicy.hasSeat(Integer.MAX_VALUE, 0));
        check("capacity cannot fall below occupancy", !EnrollmentPolicy.canChangeCapacity(1, 2));
        check("grade zero", EnrollmentPolicy.validGrade(0));
        check("grade 100", EnrollmentPolicy.validGrade(100));
        check("grade negative", !EnrollmentPolicy.validGrade(-1));
        check("grade above 100", !EnrollmentPolicy.validGrade(101));
        check("available seats", EnrollmentPolicy.available(3, 2) == 1);
        System.out.printf("Passed: %d, Failed: %d%n", passed, failed);
        if (failed > 0) System.exit(1);
    }
}

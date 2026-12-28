package com.coursehub;

import com.coursehub.model.EnrollmentPolicy;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EnrollmentPolicyTest {
    @Test
    void seatAndCapacityRules() {
        assertTrue(EnrollmentPolicy.hasSeat(3, 2));
        assertFalse(EnrollmentPolicy.hasSeat(3, 3));
        assertFalse(EnrollmentPolicy.hasSeat(3, 4));
        assertFalse(EnrollmentPolicy.hasSeat(3, -1));
        assertTrue(EnrollmentPolicy.canChangeCapacity(2, 2));
        assertFalse(EnrollmentPolicy.canChangeCapacity(1, 2));
        assertFalse(EnrollmentPolicy.canChangeCapacity(501, 0));
        assertEquals(1, EnrollmentPolicy.available(3, 2));
        assertEquals(0, EnrollmentPolicy.available(3, 3));
        assertThrows(IllegalArgumentException.class, () -> EnrollmentPolicy.available(3, 4));
    }

    @Test
    void gradesUseInclusiveBoundaries() {
        assertTrue(EnrollmentPolicy.validGrade(0));
        assertTrue(EnrollmentPolicy.validGrade(100));
        assertFalse(EnrollmentPolicy.validGrade(-1));
        assertFalse(EnrollmentPolicy.validGrade(101));
    }
}

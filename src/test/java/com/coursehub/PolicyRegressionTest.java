package com.coursehub;

import com.coursehub.model.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

class PolicyRegressionTest {
    @ParameterizedTest
    @CsvSource({"1,0,true", "1,1,false", "500,499,true", "500,500,false", "501,0,false", "2147483647,0,false", "0,0,false", "2,-1,false"})
    void seatRequiresValidCapacity(int capacity, long occupied, boolean expected) {
        assertEquals(expected, EnrollmentPolicy.hasSeat(capacity, occupied));
    }

    @Test
    void invalidCourseUpdateDoesNotMutateExistingState() {
        Instructor teacher = new Instructor("Teacher", "teacher@example.com");
        Course course = new Course("JAVA-101", "Java Basics", 4, teacher);
        assertThrows(NullPointerException.class, () -> course.update("WEB-101", "Web Basics", 5, null));
        assertEquals("JAVA-101", course.getCode());
        assertEquals("Java Basics", course.getTitle());
        assertEquals(4, course.getCapacity());
        assertSame(teacher, course.getInstructor());
    }

    @Test
    void invalidCourseTextRejected() {
        Instructor teacher = new Instructor("Teacher", "teacher@example.com");
        assertThrows(IllegalArgumentException.class, () -> new Course("", "Valid title", 3, teacher));
        assertThrows(IllegalArgumentException.class, () -> new Course("JAVA", " ", 3, teacher));
    }

    @ParameterizedTest
    @CsvSource({"0,true", "100,true", "-1,false", "101,false"})
    void gradeBoundaries(int grade, boolean expected) {
        assertEquals(expected, EnrollmentPolicy.validGrade(grade));
    }
}

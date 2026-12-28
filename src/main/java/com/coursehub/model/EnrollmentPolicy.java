package com.coursehub.model;

/** Pure business rules, independent of Spring and the persistence provider. */
public final class EnrollmentPolicy {
    private EnrollmentPolicy() {}

    public static boolean hasSeat(int capacity, long enrolled) {
        return validCapacity(capacity) && enrolled >= 0 && enrolled < capacity;
    }

    public static boolean validCapacity(int capacity) {
        return capacity >= 1 && capacity <= 500;
    }

    public static boolean canChangeCapacity(int capacity, long enrolled) {
        return validCapacity(capacity) && enrolled >= 0 && capacity >= enrolled;
    }

    public static boolean validGrade(int grade) {
        return grade >= 0 && grade <= 100;
    }

    public static long available(int capacity, long enrolled) {
        if (!validCapacity(capacity) || enrolled < 0 || enrolled > capacity) {
            throw new IllegalArgumentException("Invalid capacity or enrollment count.");
        }
        return capacity - enrolled;
    }
}

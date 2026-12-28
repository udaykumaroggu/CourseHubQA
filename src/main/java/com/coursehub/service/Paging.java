package com.coursehub.service;

import com.coursehub.exception.InvalidRequestException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.Locale;
import java.util.Set;

public final class Paging {
    private Paging() {}

    public static PageRequest sorted(int page, int size, String sort, String direction, Set<String> allowed) {
        validate(page, size);
        if (!allowed.contains(sort)) {
            throw new InvalidRequestException("Unsupported sort field. Allowed fields: " + String.join(", ", allowed));
        }
        Sort.Direction order;
        try {
            order = Sort.Direction.valueOf(direction.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new InvalidRequestException("Direction must be asc or desc.");
        }
        Sort result = Sort.by(order, sort);
        // Stable ordering when several records have the same sort value.
        if (!sort.equals("id")) result = result.and(Sort.by(Sort.Direction.ASC, "id"));
        return PageRequest.of(page, size, result);
    }

    public static PageRequest unsorted(int page, int size) {
        validate(page, size);
        return PageRequest.of(page, size);
    }

    private static void validate(int page, int size) {
        if (page < 0 || size < 1 || size > 100 || (long) page * size > Integer.MAX_VALUE) {
            throw new InvalidRequestException("Page must be non-negative; size must be 1–100 and offset within integer range.");
        }
    }
}

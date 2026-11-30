package com.dearrudam.proposal.boundary;

interface Pagination {

    record Effective(int page, int size) {
    }

    static Effective of(String page, String size) {
        return new Effective(positiveOrDefault(page, 1), positiveOrDefault(size, 10));
    }

    static int positiveOrDefault(String value, int defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            var parsed = Integer.parseInt(value);
            return parsed > 0 ? parsed : defaultValue;
        } catch (NumberFormatException _) {
            return defaultValue;
        }
    }
}

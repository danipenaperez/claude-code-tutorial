package com.dppware.service.persons.domain.model.person;

import java.util.Objects;
import java.util.regex.Pattern;

public record PhoneNumber(String value) {

    private static final Pattern E164_PATTERN = Pattern.compile("^\\+?[1-9]\\d{1,14}$");
    private static final Pattern RELAXED_PATTERN = Pattern.compile("^[+]?[0-9\\s\\-()]{7,20}$");

    public PhoneNumber {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Phone number cannot be null or empty");
        }

        String normalized = normalize(value);

        if (!E164_PATTERN.matcher(normalized).matches() && !RELAXED_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException("Invalid phone number format: " + value);
        }

        value = value.trim();
    }

    public static PhoneNumber of(String value) {
        return new PhoneNumber(value);
    }

    private static String normalize(String phoneNumber) {
        return phoneNumber.replaceAll("[\\s\\-()]", "");
    }

    public String normalized() {
        return normalize(value);
    }
}

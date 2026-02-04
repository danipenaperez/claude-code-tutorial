package com.dppware.service.persons.domain.model.person;

import java.util.Objects;

public record Address(
    String street,
    String city,
    String state,
    String postalCode,
    String country
) {

    public Address {
        if (street == null || street.isBlank()) {
            throw new IllegalArgumentException("Street cannot be null or empty");
        }
        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException("City cannot be null or empty");
        }
        if (country == null || country.isBlank()) {
            throw new IllegalArgumentException("Country cannot be null or empty");
        }

        street = street.trim();
        city = city.trim();
        state = state != null ? state.trim() : null;
        postalCode = postalCode != null ? postalCode.trim() : null;
        country = country.trim();
    }

    public static Address of(String street, String city, String state, String postalCode, String country) {
        return new Address(street, city, state, postalCode, country);
    }

    public String fullAddress() {
        StringBuilder sb = new StringBuilder();
        sb.append(street);
        sb.append(", ").append(city);
        if (state != null && !state.isBlank()) {
            sb.append(", ").append(state);
        }
        if (postalCode != null && !postalCode.isBlank()) {
            sb.append(" ").append(postalCode);
        }
        sb.append(", ").append(country);
        return sb.toString();
    }
}

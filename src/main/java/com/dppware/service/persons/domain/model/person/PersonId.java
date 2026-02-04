package com.dppware.service.persons.domain.model.person;

import java.util.Objects;

public record PersonId(Long value) {

    public PersonId {
        if (value == null) {
            throw new IllegalArgumentException("Person ID cannot be null");
        }
        if (value <= 0) {
            throw new IllegalArgumentException("Person ID must be positive");
        }
    }

    public static PersonId of(Long value) {
        return new PersonId(value);
    }
}

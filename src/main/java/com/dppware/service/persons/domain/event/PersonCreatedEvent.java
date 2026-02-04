package com.dppware.service.persons.domain.event;

import com.dppware.service.persons.domain.model.person.PersonId;
import java.time.LocalDateTime;

public record PersonCreatedEvent(
    PersonId personId,
    String email,
    String fullName,
    LocalDateTime occurredOn
) implements DomainEvent {

    public PersonCreatedEvent {
        if (personId == null) {
            throw new IllegalArgumentException("Person ID cannot be null");
        }
        if (occurredOn == null) {
            occurredOn = LocalDateTime.now();
        }
    }

    @Override
    public String eventType() {
        return "PersonCreated";
    }
}

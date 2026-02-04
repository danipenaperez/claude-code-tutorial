package com.dppware.service.persons.domain.event;

import com.dppware.service.persons.domain.model.person.PersonId;
import java.time.LocalDateTime;

public record PersonUpdatedEvent(
    PersonId personId,
    String fieldUpdated,
    String newValue,
    LocalDateTime occurredOn
) implements DomainEvent {

    public PersonUpdatedEvent {
        if (personId == null) {
            throw new IllegalArgumentException("Person ID cannot be null");
        }
        if (occurredOn == null) {
            occurredOn = LocalDateTime.now();
        }
    }

    @Override
    public String eventType() {
        return "PersonUpdated";
    }
}

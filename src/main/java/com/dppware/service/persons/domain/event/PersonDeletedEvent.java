package com.dppware.service.persons.domain.event;

import com.dppware.service.persons.domain.model.person.PersonId;
import java.time.LocalDateTime;

public record PersonDeletedEvent(
    PersonId personId,
    String email,
    LocalDateTime occurredOn
) implements DomainEvent {

    public PersonDeletedEvent {
        if (personId == null) {
            throw new IllegalArgumentException("Person ID cannot be null");
        }
        if (occurredOn == null) {
            occurredOn = LocalDateTime.now();
        }
    }

    @Override
    public String eventType() {
        return "PersonDeleted";
    }
}

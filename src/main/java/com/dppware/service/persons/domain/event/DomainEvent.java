package com.dppware.service.persons.domain.event;

import java.time.LocalDateTime;

public interface DomainEvent {
    LocalDateTime occurredOn();
    String eventType();
}

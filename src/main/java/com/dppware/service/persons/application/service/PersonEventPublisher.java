package com.dppware.service.persons.application.service;

import com.dppware.service.persons.domain.event.DomainEvent;

public interface PersonEventPublisher {
    void publish(DomainEvent event);
}

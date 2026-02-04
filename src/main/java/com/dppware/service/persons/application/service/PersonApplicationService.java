package com.dppware.service.persons.application.service;

import com.dppware.service.persons.application.dto.request.CreatePersonRequest;
import com.dppware.service.persons.application.dto.request.UpdatePersonRequest;
import com.dppware.service.persons.application.dto.response.PersonResponse;
import com.dppware.service.persons.application.mapper.PersonMapper;
import com.dppware.service.persons.domain.event.DomainEvent;
import com.dppware.service.persons.domain.model.person.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class PersonApplicationService {

    private final PersonRepository personRepository;
    private final PersonMapper personMapper;
    private final PersonEventPublisher eventPublisher;

    public PersonApplicationService(
        PersonRepository personRepository,
        PersonMapper personMapper,
        PersonEventPublisher eventPublisher
    ) {
        this.personRepository = personRepository;
        this.personMapper = personMapper;
        this.eventPublisher = eventPublisher;
    }

    public PersonResponse createPerson(CreatePersonRequest request) {
        Email email = Email.of(request.email());

        if (personRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Person with email " + email.value() + " already exists");
        }

        Person person = personMapper.toDomain(request);
        Person savedPerson = personRepository.save(person);

        publishEvents(savedPerson);

        return personMapper.toResponse(savedPerson);
    }

    @Transactional(readOnly = true)
    public PersonResponse getPersonById(Long id) {
        PersonId personId = PersonId.of(id);
        Person person = personRepository.findById(personId)
            .orElseThrow(() -> new IllegalArgumentException("Person with id " + id + " not found"));

        return personMapper.toResponse(person);
    }

    @Transactional(readOnly = true)
    public PersonResponse getPersonByEmail(String emailValue) {
        Email email = Email.of(emailValue);
        Person person = personRepository.findByEmail(email)
            .orElseThrow(() -> new IllegalArgumentException("Person with email " + emailValue + " not found"));

        return personMapper.toResponse(person);
    }

    @Transactional(readOnly = true)
    public List<PersonResponse> getAllPersons() {
        return personRepository.findAll().stream()
            .map(personMapper::toResponse)
            .collect(Collectors.toList());
    }

    public PersonResponse updatePerson(Long id, UpdatePersonRequest request) {
        PersonId personId = PersonId.of(id);
        Person person = personRepository.findById(personId)
            .orElseThrow(() -> new IllegalArgumentException("Person with id " + id + " not found"));

        if (request.firstName() != null && request.lastName() != null) {
            PersonName newName = PersonName.of(request.firstName(), request.lastName());
            person.updateName(newName);
        }

        if (request.email() != null) {
            Email newEmail = Email.of(request.email());
            if (!person.getEmail().equals(newEmail)) {
                if (personRepository.existsByEmail(newEmail)) {
                    throw new IllegalArgumentException("Person with email " + newEmail.value() + " already exists");
                }
                person.updateEmail(newEmail);
            }
        }

        if (request.phoneNumber() != null) {
            PhoneNumber newPhoneNumber = PhoneNumber.of(request.phoneNumber());
            person.updatePhoneNumber(newPhoneNumber);
        }

        if (request.address() != null) {
            Address newAddress = personMapper.toAddressDomain(request.address());
            person.updateAddress(newAddress);
        }

        Person updatedPerson = personRepository.save(person);

        publishEvents(updatedPerson);

        return personMapper.toResponse(updatedPerson);
    }

    public void deletePerson(Long id) {
        PersonId personId = PersonId.of(id);
        Person person = personRepository.findById(personId)
            .orElseThrow(() -> new IllegalArgumentException("Person with id " + id + " not found"));

        person.markAsDeleted();
        publishEvents(person);

        personRepository.delete(person);
    }

    private void publishEvents(Person person) {
        List<DomainEvent> events = person.getDomainEvents();
        events.forEach(eventPublisher::publish);
        person.clearDomainEvents();
    }
}

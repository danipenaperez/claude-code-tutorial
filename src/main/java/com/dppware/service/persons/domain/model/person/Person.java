package com.dppware.service.persons.domain.model.person;

import com.dppware.service.persons.domain.event.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Person {

    private PersonId id;
    private PersonName name;
    private Email email;
    private PhoneNumber phoneNumber;
    private Address address;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private final List<DomainEvent> domainEvents = new ArrayList<>();

    private Person() {
    }

    public static Person create(
        PersonName name,
        Email email,
        PhoneNumber phoneNumber,
        Address address
    ) {
        Objects.requireNonNull(name, "Name cannot be null");
        Objects.requireNonNull(email, "Email cannot be null");

        Person person = new Person();
        person.name = name;
        person.email = email;
        person.phoneNumber = phoneNumber;
        person.address = address;
        person.createdAt = LocalDateTime.now();
        person.updatedAt = LocalDateTime.now();

        return person;
    }

    public static Person reconstitute(
        PersonId id,
        PersonName name,
        Email email,
        PhoneNumber phoneNumber,
        Address address,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
    ) {
        Objects.requireNonNull(id, "ID cannot be null");
        Objects.requireNonNull(name, "Name cannot be null");
        Objects.requireNonNull(email, "Email cannot be null");

        Person person = new Person();
        person.id = id;
        person.name = name;
        person.email = email;
        person.phoneNumber = phoneNumber;
        person.address = address;
        person.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
        person.updatedAt = updatedAt != null ? updatedAt : LocalDateTime.now();

        return person;
    }

    public void updateName(PersonName newName) {
        Objects.requireNonNull(newName, "Name cannot be null");
        if (!this.name.equals(newName)) {
            this.name = newName;
            this.updatedAt = LocalDateTime.now();
            registerEvent(new PersonUpdatedEvent(this.id, "name", newName.fullName(), LocalDateTime.now()));
        }
    }

    public void updateEmail(Email newEmail) {
        Objects.requireNonNull(newEmail, "Email cannot be null");
        if (!this.email.equals(newEmail)) {
            this.email = newEmail;
            this.updatedAt = LocalDateTime.now();
            registerEvent(new PersonUpdatedEvent(this.id, "email", newEmail.value(), LocalDateTime.now()));
        }
    }

    public void updatePhoneNumber(PhoneNumber newPhoneNumber) {
        if (!Objects.equals(this.phoneNumber, newPhoneNumber)) {
            this.phoneNumber = newPhoneNumber;
            this.updatedAt = LocalDateTime.now();
            registerEvent(new PersonUpdatedEvent(
                this.id,
                "phoneNumber",
                newPhoneNumber != null ? newPhoneNumber.value() : null,
                LocalDateTime.now()
            ));
        }
    }

    public void updateAddress(Address newAddress) {
        if (!Objects.equals(this.address, newAddress)) {
            this.address = newAddress;
            this.updatedAt = LocalDateTime.now();
            registerEvent(new PersonUpdatedEvent(
                this.id,
                "address",
                newAddress != null ? newAddress.fullAddress() : null,
                LocalDateTime.now()
            ));
        }
    }

    public void markAsDeleted() {
        registerEvent(new PersonDeletedEvent(this.id, this.email.value(), LocalDateTime.now()));
    }

    public void assignId(PersonId id) {
        if (this.id != null) {
            throw new IllegalStateException("Cannot reassign ID to an existing person");
        }
        this.id = id;
        registerEvent(new PersonCreatedEvent(this.id, this.email.value(), this.name.fullName(), LocalDateTime.now()));
    }

    private void registerEvent(DomainEvent event) {
        this.domainEvents.add(event);
    }

    public List<DomainEvent> getDomainEvents() {
        return Collections.unmodifiableList(domainEvents);
    }

    public void clearDomainEvents() {
        this.domainEvents.clear();
    }

    public PersonId getId() {
        return id;
    }

    public PersonName getName() {
        return name;
    }

    public Email getEmail() {
        return email;
    }

    public PhoneNumber getPhoneNumber() {
        return phoneNumber;
    }

    public Address getAddress() {
        return address;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Person person = (Person) o;
        return Objects.equals(id, person.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}

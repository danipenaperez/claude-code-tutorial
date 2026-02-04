package com.dppware.service.persons.infrastructure.persistence;

import com.dppware.service.persons.domain.model.person.*;
import org.springframework.stereotype.Component;

@Component
public class PersonEntityMapper {

    public PersonJpaEntity toEntity(Person person) {
        PersonJpaEntity entity = new PersonJpaEntity();

        if (person.getId() != null) {
            entity.setId(person.getId().value());
        }

        entity.setFirstName(person.getName().firstName());
        entity.setLastName(person.getName().lastName());
        entity.setEmail(person.getEmail().value());

        if (person.getPhoneNumber() != null) {
            entity.setPhoneNumber(person.getPhoneNumber().value());
        }

        if (person.getAddress() != null) {
            entity.setAddress(toAddressEmbeddable(person.getAddress()));
        }

        entity.setCreatedAt(person.getCreatedAt());
        entity.setUpdatedAt(person.getUpdatedAt());

        return entity;
    }

    public Person toDomain(PersonJpaEntity entity) {
        PersonId id = PersonId.of(entity.getId());
        PersonName name = PersonName.of(entity.getFirstName(), entity.getLastName());
        Email email = Email.of(entity.getEmail());

        PhoneNumber phoneNumber = entity.getPhoneNumber() != null
            ? PhoneNumber.of(entity.getPhoneNumber())
            : null;

        Address address = entity.getAddress() != null
            ? toAddressDomain(entity.getAddress())
            : null;

        return Person.reconstitute(
            id,
            name,
            email,
            phoneNumber,
            address,
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }

    private AddressEmbeddable toAddressEmbeddable(Address address) {
        return new AddressEmbeddable(
            address.street(),
            address.city(),
            address.state(),
            address.postalCode(),
            address.country()
        );
    }

    private Address toAddressDomain(AddressEmbeddable embeddable) {
        return Address.of(
            embeddable.getStreet(),
            embeddable.getCity(),
            embeddable.getState(),
            embeddable.getPostalCode(),
            embeddable.getCountry()
        );
    }
}

package com.dppware.service.persons.application.mapper;

import com.dppware.service.persons.application.dto.request.AddressDto;
import com.dppware.service.persons.application.dto.request.CreatePersonRequest;
import com.dppware.service.persons.application.dto.response.AddressResponse;
import com.dppware.service.persons.application.dto.response.PersonResponse;
import com.dppware.service.persons.domain.model.person.*;
import org.springframework.stereotype.Component;

@Component
public class PersonMapper {

    public Person toDomain(CreatePersonRequest request) {
        PersonName name = PersonName.of(request.firstName(), request.lastName());
        Email email = Email.of(request.email());
        PhoneNumber phoneNumber = request.phoneNumber() != null
            ? PhoneNumber.of(request.phoneNumber())
            : null;
        Address address = request.address() != null
            ? toAddressDomain(request.address())
            : null;

        return Person.create(name, email, phoneNumber, address);
    }

    public PersonResponse toResponse(Person person) {
        return new PersonResponse(
            person.getId() != null ? person.getId().value() : null,
            person.getName().firstName(),
            person.getName().lastName(),
            person.getName().fullName(),
            person.getEmail().value(),
            person.getPhoneNumber() != null ? person.getPhoneNumber().value() : null,
            person.getAddress() != null ? toAddressResponse(person.getAddress()) : null,
            person.getCreatedAt(),
            person.getUpdatedAt()
        );
    }

    public Address toAddressDomain(AddressDto dto) {
        return Address.of(
            dto.street(),
            dto.city(),
            dto.state(),
            dto.postalCode(),
            dto.country()
        );
    }

    public AddressResponse toAddressResponse(Address address) {
        return new AddressResponse(
            address.street(),
            address.city(),
            address.state(),
            address.postalCode(),
            address.country()
        );
    }
}

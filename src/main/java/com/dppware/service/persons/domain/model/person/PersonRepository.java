package com.dppware.service.persons.domain.model.person;

import java.util.List;
import java.util.Optional;

public interface PersonRepository {

    Person save(Person person);

    Optional<Person> findById(PersonId id);

    Optional<Person> findByEmail(Email email);

    List<Person> findAll();

    void delete(Person person);

    boolean existsByEmail(Email email);
}

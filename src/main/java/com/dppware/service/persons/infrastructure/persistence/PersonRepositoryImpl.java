package com.dppware.service.persons.infrastructure.persistence;

import com.dppware.service.persons.domain.model.person.*;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class PersonRepositoryImpl implements PersonRepository {

    private final PersonJpaRepository jpaRepository;
    private final PersonEntityMapper entityMapper;

    public PersonRepositoryImpl(PersonJpaRepository jpaRepository, PersonEntityMapper entityMapper) {
        this.jpaRepository = jpaRepository;
        this.entityMapper = entityMapper;
    }

    @Override
    public Person save(Person person) {
        PersonJpaEntity entity = entityMapper.toEntity(person);
        PersonJpaEntity savedEntity = jpaRepository.save(entity);
        Person savedPerson = entityMapper.toDomain(savedEntity);

        if (person.getId() == null) {
            person.assignId(savedPerson.getId());
        }

        return savedPerson;
    }

    @Override
    public Optional<Person> findById(PersonId id) {
        return jpaRepository.findById(id.value())
            .map(entityMapper::toDomain);
    }

    @Override
    public Optional<Person> findByEmail(Email email) {
        return jpaRepository.findByEmail(email.value())
            .map(entityMapper::toDomain);
    }

    @Override
    public List<Person> findAll() {
        return jpaRepository.findAll().stream()
            .map(entityMapper::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public void delete(Person person) {
        if (person.getId() != null) {
            jpaRepository.deleteById(person.getId().value());
        }
    }

    @Override
    public boolean existsByEmail(Email email) {
        return jpaRepository.existsByEmail(email.value());
    }
}

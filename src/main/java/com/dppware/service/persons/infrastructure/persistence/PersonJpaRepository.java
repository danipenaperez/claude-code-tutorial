package com.dppware.service.persons.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PersonJpaRepository extends JpaRepository<PersonJpaEntity, Long> {
    Optional<PersonJpaEntity> findByEmail(String email);
    boolean existsByEmail(String email);
}

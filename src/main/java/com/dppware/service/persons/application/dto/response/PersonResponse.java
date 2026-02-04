package com.dppware.service.persons.application.dto.response;

import java.time.LocalDateTime;

public record PersonResponse(
    Long id,
    String firstName,
    String lastName,
    String fullName,
    String email,
    String phoneNumber,
    AddressResponse address,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
}

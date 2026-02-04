package com.dppware.service.persons.application.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CreatePersonRequest(
    @NotBlank(message = "First name is required")
    String firstName,

    @NotBlank(message = "Last name is required")
    String lastName,

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    String email,

    @Pattern(regexp = "^[+]?[0-9\\s\\-()]{7,20}$", message = "Phone number must be valid")
    String phoneNumber,

    @Valid
    AddressDto address
) {
}

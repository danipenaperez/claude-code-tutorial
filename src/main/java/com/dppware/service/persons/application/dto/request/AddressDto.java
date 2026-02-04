package com.dppware.service.persons.application.dto.request;

import jakarta.validation.constraints.NotBlank;

public record AddressDto(
    @NotBlank(message = "Street is required")
    String street,

    @NotBlank(message = "City is required")
    String city,

    String state,

    String postalCode,

    @NotBlank(message = "Country is required")
    String country
) {
}

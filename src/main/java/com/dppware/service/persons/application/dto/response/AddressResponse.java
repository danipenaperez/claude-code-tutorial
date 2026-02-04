package com.dppware.service.persons.application.dto.response;

public record AddressResponse(
    String street,
    String city,
    String state,
    String postalCode,
    String country
) {
    public String fullAddress() {
        StringBuilder sb = new StringBuilder();
        sb.append(street);
        sb.append(", ").append(city);
        if (state != null && !state.isBlank()) {
            sb.append(", ").append(state);
        }
        if (postalCode != null && !postalCode.isBlank()) {
            sb.append(" ").append(postalCode);
        }
        sb.append(", ").append(country);
        return sb.toString();
    }
}

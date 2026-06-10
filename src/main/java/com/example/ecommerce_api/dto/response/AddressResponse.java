package com.example.ecommerce_api.dto.response;

import com.example.ecommerce_api.domain.entity.Address;

public record AddressResponse(
        Long id,
        String label,
        String zipCode,
        String street,
        String number,
        String complement,
        String neighborhood,
        String city,
        String state,
        boolean isDefault
) {
    public static AddressResponse from(Address a) {
        return new AddressResponse(
                a.getId(),
                a.getLabel(),
                a.getZipCode(),
                a.getStreet(),
                a.getNumber(),
                a.getComplement(),
                a.getNeighborhood(),
                a.getCity(),
                a.getState(),
                a.isDefault()
        );
    }
}

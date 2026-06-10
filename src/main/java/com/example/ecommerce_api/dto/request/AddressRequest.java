package com.example.ecommerce_api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AddressRequest(

        @Size(max = 50)
        String label,

        @NotBlank(message = "CEP é obrigatório.")
        @Pattern(regexp = "\\d{8}", message = "CEP deve conter 8 dígitos numéricos.")
        String zipCode,

        @NotBlank(message = "Logradouro é obrigatório.")
        String street,

        @NotBlank(message = "Número é obrigatório.")
        String number,

        String complement,

        @NotBlank(message = "Bairro é obrigatório.")
        String neighborhood,

        @NotBlank(message = "Cidade é obrigatória.")
        String city,

        @NotBlank(message = "Estado é obrigatório.")
        @Size(min = 2, max = 2, message = "Estado deve ter 2 caracteres.")
        String state,

        boolean isDefault
) {}
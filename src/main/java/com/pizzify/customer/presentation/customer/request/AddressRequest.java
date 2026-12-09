package com.pizzify.customer.presentation.customer.request;

import com.pizzify.customer.application.common.AddressInput;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record AddressRequest(
    @NotBlank(message = "O logradouro é obrigatório.")
    String street,

    @NotBlank(message = "O número é obrigatório.")
    String number,

    String complement,

    @NotBlank(message = "O bairro é obrigatório.")
    String district,

    @NotBlank(message = "A cidade é obrigatória.")
    String city,

    @NotBlank(message = "A UF é obrigatória.")
    @Size(min = 2, max = 2, message = "A UF deve ter 2 letras.")
    String state,

    @NotBlank(message = "O CEP é obrigatório.")
    String zipCode
) {

    public AddressInput from() {
        return new AddressInput(street, number, complement, district, city, state, zipCode);
    }

    public static List<AddressInput> from(List<AddressRequest> addresses) {
        if (addresses == null) {
            return List.of();
        }
        return addresses.stream()
            .map(AddressRequest::from)
            .toList();
    }
}

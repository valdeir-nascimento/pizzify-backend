package com.pizzify.product.presentation.product.request;

import com.pizzify.product.application.create.CreateProductCommand;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateProductRequest(
    @NotBlank(message = "O nome do produto é obrigatório.")
    @Size(max = 150, message = "O nome do produto deve ter no máximo 150 caracteres.")
    String name,

    @Size(max = 500, message = "A descrição deve ter no máximo 500 caracteres.")
    String description,

    @NotNull(message = "A categoria é obrigatória.")
    UUID categoryId,

    @NotNull(message = "O preço é obrigatório.")
    @Positive(message = "O preço deve ser positivo.")
    BigDecimal price) {

    public CreateProductCommand from() {
        return new CreateProductCommand(name, description, categoryId, price);
    }
}

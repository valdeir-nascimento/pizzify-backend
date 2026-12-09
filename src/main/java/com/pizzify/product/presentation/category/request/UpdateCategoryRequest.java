package com.pizzify.product.presentation.category.request;

import com.pizzify.product.application.category.update.UpdateCategoryCommand;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record UpdateCategoryRequest(
    @NotBlank(message = "O nome da categoria é obrigatório.")
    @Size(max = 120, message = "O nome da categoria deve ter no máximo 120 caracteres.")
    String name) {

    public UpdateCategoryCommand from(final UUID id) {
        return new UpdateCategoryCommand(id, name);
    }
}

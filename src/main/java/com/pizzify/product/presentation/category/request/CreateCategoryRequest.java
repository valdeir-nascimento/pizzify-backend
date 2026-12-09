package com.pizzify.product.presentation.category.request;

import com.pizzify.product.application.category.create.CreateCategoryCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCategoryRequest(
    @NotBlank(message = "O nome da categoria é obrigatório.")
    @Size(max = 120, message = "O nome da categoria deve ter no máximo 120 caracteres.")
    String name
) {

    public CreateCategoryCommand from() {
        return new CreateCategoryCommand(name);
    }
}

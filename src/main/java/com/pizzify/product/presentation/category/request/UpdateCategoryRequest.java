package com.pizzify.product.presentation.category.request;

import com.pizzify.product.application.category.update.UpdateCategoryCommand;

import java.util.UUID;

public record UpdateCategoryRequest(String name) {

    public UpdateCategoryCommand from(final UUID id) {
        return new UpdateCategoryCommand(id, name);
    }
}

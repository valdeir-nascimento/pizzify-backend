package com.pizzify.product.presentation.category.request;

import com.pizzify.product.application.category.create.CreateCategoryCommand;

public record CreateCategoryRequest(String name) {

    public CreateCategoryCommand from() {
        return new CreateCategoryCommand(name);
    }
}

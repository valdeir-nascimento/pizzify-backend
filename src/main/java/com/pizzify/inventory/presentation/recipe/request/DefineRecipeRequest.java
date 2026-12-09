package com.pizzify.inventory.presentation.recipe.request;

import com.pizzify.inventory.application.recipe.define.DefineRecipeCommand;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record DefineRecipeRequest(
    @Valid
    List<Item> items) {

    public record Item(
        @NotNull(message = "O insumo é obrigatório.")
        UUID stockItemId,

        @NotNull(message = "A quantidade por unidade é obrigatória.")
        @Positive(message = "A quantidade por unidade deve ser positiva.")
        BigDecimal quantityPerUnit) {
    }

    public DefineRecipeCommand from(final UUID productId) {
        final List<DefineRecipeCommand.Item> commandItems = (items == null ? List.<Item>of() : items).stream()
            .map(it -> new DefineRecipeCommand.Item(it.stockItemId(), it.quantityPerUnit()))
            .toList();
        return new DefineRecipeCommand(productId, commandItems);
    }
}

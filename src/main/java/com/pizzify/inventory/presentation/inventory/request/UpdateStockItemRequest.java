package com.pizzify.inventory.presentation.inventory.request;

import com.pizzify.inventory.application.stockitem.update.UpdateStockItemCommand;
import com.pizzify.inventory.domain.enums.UnitOfMeasure;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record UpdateStockItemRequest(
    @NotBlank(message = "O nome do insumo é obrigatório.")
    @Size(max = 150, message = "O nome do insumo deve ter no máximo 150 caracteres.")
    String name,

    @NotNull(message = "A unidade de medida é obrigatória.")
    UnitOfMeasure unitOfMeasure,

    @NotNull(message = "A quantidade mínima é obrigatória.")
    @PositiveOrZero(message = "A quantidade mínima não pode ser negativa.")
    BigDecimal minimumQuantity) {

    public UpdateStockItemCommand from(final UUID id) {
        return new UpdateStockItemCommand(id, name, unitOfMeasure, minimumQuantity);
    }
}

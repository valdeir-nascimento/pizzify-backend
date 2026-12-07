package com.pizzify.inventory.application.stockitem.registermovement;

import com.pizzify.inventory.application.common.InventoryRefusals;
import com.pizzify.inventory.application.common.StockMovementResponse;
import com.pizzify.inventory.domain.aggregate.StockItem;
import com.pizzify.inventory.domain.aggregate.StockItemId;
import com.pizzify.inventory.domain.aggregate.StockMovement;
import com.pizzify.inventory.domain.enums.InventoryErrorCodes;
import com.pizzify.inventory.domain.gateway.StockItemPersistenceGateway;
import com.pizzify.inventory.domain.gateway.StockMovementPersistenceGateway;
import com.pizzify.inventory.domain.valueobject.Quantity;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import com.pizzify.shared.domain.validation.handler.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RegisterStockMovementUseCaseImpl implements RegisterStockMovementUseCase {

    private final StockItemPersistenceGateway stockItemPersistence;
    private final StockMovementPersistenceGateway movementPersistence;

    @Override
    @Transactional
    public Result<StockMovementResponse> execute(final RegisterStockMovementCommand command) {
        final Optional<StockItem> found = stockItemPersistence.findById(StockItemId.of(command.itemId()));
        if (found.isEmpty()) {
            return Result.failure(InventoryRefusals.itemNotFound());
        }

        final StockItem item = found.get();
        final Notification notification = Notification.create();

        final StockMovement movement = notification.validate(() -> {
            item.requireActive();
            final Quantity quantity = StockMovement.quantityOf(command.quantity());
            return switch (command.type()) {
                case ENTRY -> {
                    final StockMovement built = StockMovement.entry(item.getId(), quantity, command.reason());
                    item.receive(quantity);
                    yield built;
                }
                case ISSUE -> {
                    final StockMovement built = StockMovement.issue(item.getId(), quantity, command.reason());
                    item.issue(quantity);
                    yield built;
                }
                case LOSS -> {
                    final StockMovement built = StockMovement.loss(item.getId(), quantity, command.reason());
                    item.issue(quantity);
                    yield built;
                }
                case ADJUSTMENT -> throw DomainException.with(ErrorMessage.of(
                    InventoryErrorCodes.INVENTORY_MOVEMENT_QUANTITY_INVALID,
                    "Ajuste de inventário tem endpoint próprio (/adjust).",
                    "type")
                );
            };
        });

        if (notification.hasErrors()) {
            return Result.failure(InventoryRefusals.from(notification));
        }

        stockItemPersistence.save(item);
        movementPersistence.save(movement);
        return Result.success(StockMovementResponse.from(movement));
    }
}

package com.pizzify.kitchen.domain.validator;

import com.pizzify.kitchen.domain.aggregate.KitchenTicket;
import com.pizzify.kitchen.domain.aggregate.TicketItem;
import com.pizzify.kitchen.domain.enums.KitchenErrorCodes;
import com.pizzify.shared.domain.validation.ValidationHandler;
import com.pizzify.shared.domain.validation.Validator;

public class KitchenTicketValidator extends Validator {

    private final KitchenTicket ticket;

    public KitchenTicketValidator(final KitchenTicket ticket, final ValidationHandler handler) {
        super(handler);
        this.ticket = ticket;
    }

    @Override
    public void validate() {
        validateItems();
    }

    private void validateItems() {
        if (ticket.getItems() == null || ticket.getItems().isEmpty()) {
            addError(KitchenErrorCodes.KITCHEN_ITEMS_REQUIRED, "A comanda deve conter ao menos um item.", "items");
            return;
        }
        for (final TicketItem item : ticket.getItems()) {
            addErrorIf(
                item.getQuantity() < 1,
                KitchenErrorCodes.KITCHEN_ITEM_QUANTITY_INVALID,
                "A quantidade de cada item deve ser no mínimo 1.",
                "items"
            );
        }
    }
}

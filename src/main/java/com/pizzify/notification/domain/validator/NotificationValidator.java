package com.pizzify.notification.domain.validator;

import com.pizzify.notification.domain.aggregate.Notification;
import com.pizzify.notification.domain.enums.NotificationErrorCodes;
import com.pizzify.shared.domain.validation.ValidationHandler;
import com.pizzify.shared.domain.validation.Validator;

public class NotificationValidator extends Validator {

    private final Notification notification;

    public NotificationValidator(final Notification notification, final ValidationHandler handler) {
        super(handler);
        this.notification = notification;
    }

    @Override
    public void validate() {
        addErrorIf(
            notification.getOrderId() == null,
            NotificationErrorCodes.NOTIFICATION_ORDER_NOT_FOUND,
            "O pedido do aviso é obrigatório.",
            "orderId"
        );
        addErrorIf(
            notification.getCustomerId() == null,
            NotificationErrorCodes.NOTIFICATION_CUSTOMER_NOT_FOUND,
            "O cliente do aviso é obrigatório.",
            "customerId"
        );
        addErrorIf(
            notification.getRecipient() == null,
            NotificationErrorCodes.NOTIFICATION_RECIPIENT_INVALID,
            "O destinatário do aviso é obrigatório.",
            "recipient"
        );
        addErrorIf(
            notification.getChannel() == null,
            NotificationErrorCodes.NOTIFICATION_VALIDATION_FAILED,
            "O canal do aviso é obrigatório.",
            "channel"
        );
        addErrorIf(
            notification.getEvent() == null,
            NotificationErrorCodes.NOTIFICATION_VALIDATION_FAILED,
            "O evento do aviso é obrigatório.",
            "event"
        );
        addErrorIf(
            notification.getContent() == null || notification.getContent().isBlank(),
            NotificationErrorCodes.NOTIFICATION_CONTENT_REQUIRED,
            "O conteúdo do aviso é obrigatório.",
            "content"
        );
    }
}

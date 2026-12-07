package com.pizzify.notification.application.retrieve.get;

import com.pizzify.notification.application.common.NotificationRefusals;
import com.pizzify.notification.application.common.NotificationResponse;
import com.pizzify.notification.domain.aggregate.NotificationId;
import com.pizzify.notification.domain.gateway.NotificationPersistenceGateway;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetNotificationByIdUseCaseImpl implements GetNotificationByIdUseCase {

    private final NotificationPersistenceGateway persistence;

    @Override
    @Transactional(readOnly = true)
    public Result<NotificationResponse> execute(final GetNotificationByIdQuery query) {
        return persistence.findById(NotificationId.of(query.id()))
            .map(notification -> Result.success(NotificationResponse.from(notification)))
            .orElseGet(() -> Result.failure(NotificationRefusals.notificationNotFound()));
    }
}

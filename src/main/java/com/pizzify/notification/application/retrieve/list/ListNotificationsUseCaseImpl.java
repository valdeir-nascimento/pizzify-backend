package com.pizzify.notification.application.retrieve.list;

import com.pizzify.notification.application.common.NotificationResponse;
import com.pizzify.notification.domain.aggregate.Notification;
import com.pizzify.notification.domain.gateway.NotificationQueryGateway;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListNotificationsUseCaseImpl implements ListNotificationsUseCase {

    private final NotificationQueryGateway query;

    @Override
    @Transactional(readOnly = true)
    public Result<PageResult<NotificationResponse>> execute(final ListNotificationsQuery q) {
        final int page = Math.max(q.page(), 0);
        final int size = q.size() <= 0 ? 20 : Math.min(q.size(), 100);

        final List<Notification> notifications =
            query.findAll(q.status(), q.channel(), q.event(), q.from(), q.to(), page, size);
        final long total = query.count(q.status(), q.channel(), q.event(), q.from(), q.to());

        final List<NotificationResponse> content = notifications.stream()
            .map(NotificationResponse::from)
            .toList();

        return Result.success(PageResult.of(content, page, size, total));
    }
}

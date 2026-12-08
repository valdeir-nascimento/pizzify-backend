package com.pizzify.application.notification.retrieve.listbyorder;

import com.pizzify.notification.application.common.NotificationResponse;
import com.pizzify.notification.application.retrieve.listbyorder.ListNotificationsByOrderQuery;
import com.pizzify.notification.application.retrieve.listbyorder.ListNotificationsByOrderUseCaseImpl;
import com.pizzify.notification.domain.gateway.NotificationQueryGateway;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static com.pizzify.notification.support.NotificationTestDataBuilder.aSentNotification;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ListNotificationsByOrderUseCase")
class ListNotificationsByOrderUseCaseTest {

    @Mock
    NotificationQueryGateway query;

    ListNotificationsByOrderUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new ListNotificationsByOrderUseCaseImpl(query);
    }

    @Test
    @DisplayName("Returns the notifications of the order")
    void givenNotifications_whenListingByOrder_thenList() {
        when(query.findByOrderId(any())).thenReturn(List.of(aSentNotification().build(), aSentNotification().build()));

        Result<List<NotificationResponse>> result = useCase.execute(new ListNotificationsByOrderQuery(UUID.randomUUID()));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value()).hasSize(2);
    }

    @Test
    @DisplayName("Returns an empty list when the order has no notifications")
    void givenNone_whenListingByOrder_thenEmpty() {
        when(query.findByOrderId(any())).thenReturn(List.of());

        Result<List<NotificationResponse>> result = useCase.execute(new ListNotificationsByOrderQuery(UUID.randomUUID()));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value()).isEmpty();
    }
}

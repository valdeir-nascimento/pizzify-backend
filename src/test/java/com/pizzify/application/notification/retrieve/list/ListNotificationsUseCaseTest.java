package com.pizzify.application.notification.retrieve.list;

import com.pizzify.notification.application.common.NotificationResponse;
import com.pizzify.notification.application.retrieve.list.ListNotificationsQuery;
import com.pizzify.notification.application.retrieve.list.ListNotificationsUseCaseImpl;
import com.pizzify.notification.domain.enums.NotificationChannel;
import com.pizzify.notification.domain.enums.NotificationEvent;
import com.pizzify.notification.domain.enums.NotificationStatus;
import com.pizzify.notification.domain.gateway.NotificationQueryGateway;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static com.pizzify.notification.support.NotificationTestDataBuilder.aSentNotification;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ListNotificationsUseCase")
class ListNotificationsUseCaseTest {

    @Mock
    NotificationQueryGateway query;

    ListNotificationsUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new ListNotificationsUseCaseImpl(query);
    }

    @Test
    @DisplayName("Filters by status/channel/event/period and paginates")
    void givenFilters_whenListing_thenPage() {
        when(query.findAll(eq(NotificationStatus.SENT), eq(NotificationChannel.EMAIL), eq(NotificationEvent.ORDER_CONFIRMED), any(), any(), anyInt(), anyInt()))
            .thenReturn(List.of(aSentNotification().build()));
        when(query.count(eq(NotificationStatus.SENT), eq(NotificationChannel.EMAIL), eq(NotificationEvent.ORDER_CONFIRMED), any(), any()))
            .thenReturn(1L);

        Result<PageResult<NotificationResponse>> result = useCase.execute(new ListNotificationsQuery(
            0, 20, NotificationStatus.SENT, NotificationChannel.EMAIL, NotificationEvent.ORDER_CONFIRMED, null, null));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().content()).hasSize(1);
        assertThat(result.value().totalElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("Returns an empty page when nothing matches")
    void givenNoMatch_whenListing_thenEmptyPage() {
        when(query.findAll(any(), any(), any(), any(), any(), anyInt(), anyInt())).thenReturn(List.of());
        when(query.count(any(), any(), any(), any(), any())).thenReturn(0L);

        Result<PageResult<NotificationResponse>> result = useCase.execute(new ListNotificationsQuery(
            0, 20, NotificationStatus.FAILED, null, null, null, null));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().content()).isEmpty();
        assertThat(result.value().totalElements()).isZero();
    }
}

package com.pizzify.kitchen.infrastructure;

import com.pizzify.kitchen.infrastructure.acl.OrderProgressionAdapter;
import com.pizzify.order.application.common.OrderResponse;
import com.pizzify.order.application.facade.OrderFacade;
import com.pizzify.shared.application.ApplicationError;
import com.pizzify.shared.application.ErrorType;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Prova a semântica best-effort da ACL de saída (FR-015 / KIT-SIG-001): nem uma recusa de negócio
 * devolvida como {@code Result}, nem uma exceção técnica da chamada externa, escapam do adapter — o
 * estado {@code READY} da comanda nunca é posto em risco pelo contexto {@code order}.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("OrderProgressionAdapter (best-effort)")
class OrderProgressionAdapterTest {

    @Mock
    OrderFacade orderFacade;

    OrderProgressionAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new OrderProgressionAdapter(orderFacade);
    }

    @Test
    @DisplayName("Does not throw when the order advance is refused (business failure as a value)")
    void givenAdvanceRefused_whenSignalling_thenSwallow() {
        when(orderFacade.advance(any())).thenReturn(
            Result.<OrderResponse>failure(ApplicationError.of(
                ErrorType.CONFLICT, "order.transition.invalid", "Pedido em estado terminal.")));

        assertThatCode(() -> adapter.advanceAfterReady(UUID.randomUUID())).doesNotThrowAnyException();
        verify(orderFacade).advance(any());
    }

    @Test
    @DisplayName("Does not propagate a technical exception thrown by the facade")
    void givenAdvanceThrows_whenSignalling_thenSwallow() {
        when(orderFacade.advance(any())).thenThrow(new RuntimeException("order service down"));

        assertThatCode(() -> adapter.advanceAfterReady(UUID.randomUUID())).doesNotThrowAnyException();
        verify(orderFacade).advance(any());
    }
}

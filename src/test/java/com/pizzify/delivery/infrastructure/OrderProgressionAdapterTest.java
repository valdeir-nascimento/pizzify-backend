package com.pizzify.delivery.infrastructure;

import com.pizzify.delivery.infrastructure.acl.OrderAdvanceTransaction;
import com.pizzify.delivery.infrastructure.acl.OrderProgressionAdapter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

/**
 * Prova a semântica best-effort da ACL de saída (DEL-SIG-001 / FR-019, FR-020): uma exceção técnica ao
 * avançar o pedido (em transação própria, {@link OrderAdvanceTransaction}) é absorvida pelo adapter — o
 * estado {@code DELIVERED} da entrega (verdade da logística) nunca é posto em risco pelo contexto
 * {@code order}.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("OrderProgressionAdapter (best-effort)")
class OrderProgressionAdapterTest {

    @Mock
    OrderAdvanceTransaction orderAdvanceTransaction;

    OrderProgressionAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new OrderProgressionAdapter(orderAdvanceTransaction);
    }

    @Test
    @DisplayName("Delegates the advance to its own (REQUIRES_NEW) transaction")
    void givenOrderId_whenSignalling_thenDelegatesToNewTransaction() {
        UUID orderId = UUID.randomUUID();

        adapter.advanceAfterDelivered(orderId);

        verify(orderAdvanceTransaction).advance(orderId);
    }

    @Test
    @DisplayName("Does not propagate a technical failure from the advance transaction")
    void givenAdvanceThrows_whenSignalling_thenSwallow() {
        UUID orderId = UUID.randomUUID();
        doThrow(new RuntimeException("order service down")).when(orderAdvanceTransaction).advance(orderId);

        assertThatCode(() -> adapter.advanceAfterDelivered(orderId)).doesNotThrowAnyException();
    }
}

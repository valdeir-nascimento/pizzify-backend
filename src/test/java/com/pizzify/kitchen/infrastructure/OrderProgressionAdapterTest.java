package com.pizzify.kitchen.infrastructure;

import com.pizzify.kitchen.infrastructure.acl.OrderAdvanceTransaction;
import com.pizzify.kitchen.infrastructure.acl.OrderProgressionAdapter;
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
 * Prova a semântica best-effort da ACL de saída (FR-015 / KIT-SIG-001): uma exceção técnica ao avançar
 * o pedido (em transação própria, {@link OrderAdvanceTransaction}) é absorvida pelo adapter — o estado
 * {@code READY} da comanda nunca é posto em risco pelo contexto {@code order}. As recusas de negócio
 * (valor, não exceção) são tratadas dentro de {@link OrderAdvanceTransaction}.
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

        adapter.advanceAfterReady(orderId);

        verify(orderAdvanceTransaction).advance(orderId);
    }

    @Test
    @DisplayName("Does not propagate a technical failure from the advance transaction")
    void givenAdvanceThrows_whenSignalling_thenSwallow() {
        UUID orderId = UUID.randomUUID();
        doThrow(new RuntimeException("order service down")).when(orderAdvanceTransaction).advance(orderId);

        assertThatCode(() -> adapter.advanceAfterReady(orderId)).doesNotThrowAnyException();
    }
}

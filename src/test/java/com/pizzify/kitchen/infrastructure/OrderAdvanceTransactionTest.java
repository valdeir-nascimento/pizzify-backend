package com.pizzify.kitchen.infrastructure;

import com.pizzify.kitchen.infrastructure.acl.OrderAdvanceTransaction;
import com.pizzify.order.application.advance.AdvanceOrderStatusCommand;
import com.pizzify.order.application.common.OrderResponse;
import com.pizzify.order.application.facade.OrderProgressionFacade;
import com.pizzify.shared.application.ApplicationError;
import com.pizzify.shared.application.ErrorType;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Executor do avanço do pedido (REQUIRES_NEW). Delega à porta pública do {@code order} com o id certo;
 * uma recusa de negócio ({@link Result} de falha) é logada sem lançar (a transação própria commita),
 * enquanto uma falha técnica propaga — para que só a transação do avanço sofra rollback e o
 * {@link com.pizzify.kitchen.infrastructure.acl.OrderProgressionAdapter} a absorva.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("OrderAdvanceTransaction")
class OrderAdvanceTransactionTest {

    @Mock
    OrderProgressionFacade orderFacade;

    OrderAdvanceTransaction advancer;

    @BeforeEach
    void setUp() {
        advancer = new OrderAdvanceTransaction(orderFacade);
    }

    @Test
    @DisplayName("Advances the given order through the public facade")
    void givenOrderId_whenAdvancing_thenCallsFacadeWithCommand() {
        UUID orderId = UUID.randomUUID();
        when(orderFacade.advance(any())).thenReturn(
            Result.<OrderResponse>failure(ApplicationError.of(
                ErrorType.CONFLICT, "order.transition.invalid", "Pedido em estado terminal.")));

        advancer.advance(orderId);

        ArgumentCaptor<AdvanceOrderStatusCommand> captor = ArgumentCaptor.forClass(AdvanceOrderStatusCommand.class);
        verify(orderFacade).advance(captor.capture());
        assertThat(captor.getValue().id()).isEqualTo(orderId);
    }

    @Test
    @DisplayName("Does not throw when the order advance is refused (business failure as a value)")
    void givenAdvanceRefused_whenAdvancing_thenNoThrow() {
        when(orderFacade.advance(any())).thenReturn(
            Result.<OrderResponse>failure(ApplicationError.of(
                ErrorType.CONFLICT, "order.transition.invalid", "Pedido em estado terminal.")));

        assertThatCode(() -> advancer.advance(UUID.randomUUID())).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Propagates a technical exception so its own transaction rolls back")
    void givenTechnicalFailure_whenAdvancing_thenPropagates() {
        when(orderFacade.advance(any())).thenThrow(new RuntimeException("order service down"));

        assertThatThrownBy(() -> advancer.advance(UUID.randomUUID()))
            .isInstanceOf(RuntimeException.class);
    }
}

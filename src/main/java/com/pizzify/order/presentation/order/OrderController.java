package com.pizzify.order.presentation.order;

import com.pizzify.order.presentation.order.openapi.OrderControllerOpenApi;
import com.pizzify.order.application.advance.AdvanceOrderStatusCommand;
import com.pizzify.order.application.cancel.CancelOrderCommand;
import com.pizzify.order.application.facade.OrderFacade;
import com.pizzify.order.application.retrieve.get.GetOrderByIdQuery;
import com.pizzify.order.application.retrieve.list.ListOrdersQuery;
import com.pizzify.order.domain.enums.OrderStatus;
import com.pizzify.order.presentation.order.request.PlaceOrderRequest;
import com.pizzify.shared.presentation.ResponseFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController implements OrderControllerOpenApi {

    private final OrderFacade orderFacade;

    @Override
    @PostMapping
    public ResponseEntity<Object> place(@Valid @RequestBody PlaceOrderRequest request) {
        return ResponseFactory.created(orderFacade.place(request.from()));
    }

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<Object> getById(@PathVariable UUID id) {
        return ResponseFactory.ok(orderFacade.getById(new GetOrderByIdQuery(id)));
    }

    @Override
    @GetMapping
    public ResponseEntity<Object> list(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(required = false) UUID customerId,
        @RequestParam(required = false) OrderStatus status) {
        return ResponseFactory.ok(orderFacade.list(new ListOrdersQuery(page, size, customerId, status)));
    }

    @Override
    @PostMapping("/{id}/advance")
    public ResponseEntity<Object> advance(@PathVariable UUID id) {
        return ResponseFactory.ok(orderFacade.advance(new AdvanceOrderStatusCommand(id)));
    }

    @Override
    @PostMapping("/{id}/cancel")
    public ResponseEntity<Object> cancel(@PathVariable UUID id) {
        return ResponseFactory.ok(orderFacade.cancel(new CancelOrderCommand(id)));
    }
}

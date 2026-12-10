package com.pizzify.delivery.presentation.delivery;

import com.pizzify.delivery.presentation.delivery.openapi.DeliveryControllerOpenApi;
import com.pizzify.delivery.application.confirm.ConfirmDeliveryCommand;
import com.pizzify.delivery.application.facade.DeliveryFacade;
import com.pizzify.delivery.application.retrieve.get.GetDeliveryByIdQuery;
import com.pizzify.delivery.application.retrieve.getbyorder.GetDeliveryByOrderQuery;
import com.pizzify.delivery.application.retrieve.list.ListDeliveriesQuery;
import com.pizzify.delivery.domain.enums.DeliveryStatus;
import com.pizzify.delivery.presentation.delivery.request.DispatchDeliveryRequest;
import com.pizzify.delivery.presentation.delivery.request.FailDeliveryRequest;
import com.pizzify.delivery.presentation.delivery.request.RegisterDeliveryRequest;
import com.pizzify.shared.presentation.ResponseFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/deliveries")
@RequiredArgsConstructor
public class DeliveryController implements DeliveryControllerOpenApi {

    private final DeliveryFacade deliveryFacade;

    @Override
    @PostMapping
    public ResponseEntity<Object> register(@Valid @RequestBody RegisterDeliveryRequest request) {
        return ResponseFactory.created(deliveryFacade.register(request.from()));
    }

    @Override
    @GetMapping
    public ResponseEntity<Object> list(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(required = false) DeliveryStatus status,
        @RequestParam(required = false) UUID courierId) {
        return ResponseFactory.ok(deliveryFacade.list(new ListDeliveriesQuery(page, size, status, courierId)));
    }

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<Object> getById(@PathVariable UUID id) {
        return ResponseFactory.ok(deliveryFacade.getById(new GetDeliveryByIdQuery(id)));
    }

    @Override
    @GetMapping("/by-order/{orderId}")
    public ResponseEntity<Object> getByOrder(@PathVariable UUID orderId) {
        return ResponseFactory.ok(deliveryFacade.getByOrder(new GetDeliveryByOrderQuery(orderId)));
    }

    @Override
    @PostMapping("/{id}/dispatch")
    public ResponseEntity<Object> dispatch(@PathVariable UUID id, @Valid @RequestBody DispatchDeliveryRequest request) {
        return ResponseFactory.ok(deliveryFacade.dispatch(request.from(id)));
    }

    @Override
    @PostMapping("/{id}/deliver")
    public ResponseEntity<Object> deliver(@PathVariable UUID id) {
        return ResponseFactory.ok(deliveryFacade.confirmDelivery(new ConfirmDeliveryCommand(id)));
    }

    @Override
    @PostMapping("/{id}/fail")
    public ResponseEntity<Object> fail(@PathVariable UUID id, @Valid @RequestBody FailDeliveryRequest request) {
        return ResponseFactory.ok(deliveryFacade.fail(request.from(id)));
    }
}

package com.pizzify.kitchen.presentation.kitchen;

import com.pizzify.kitchen.presentation.kitchen.openapi.KitchenControllerOpenApi;
import com.pizzify.kitchen.application.cancel.CancelKitchenTicketCommand;
import com.pizzify.kitchen.application.facade.KitchenFacade;
import com.pizzify.kitchen.application.retrieve.get.GetKitchenTicketByIdQuery;
import com.pizzify.kitchen.application.retrieve.get.GetKitchenTicketByOrderQuery;
import com.pizzify.kitchen.application.retrieve.queue.ListProductionQueueQuery;
import com.pizzify.kitchen.application.ready.MarkTicketReadyCommand;
import com.pizzify.kitchen.application.start.StartPreparationCommand;
import com.pizzify.kitchen.domain.enums.ProductionStatus;
import com.pizzify.kitchen.presentation.kitchen.request.OpenKitchenTicketRequest;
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
@RequestMapping("/api/v1/kitchen/tickets")
@RequiredArgsConstructor
public class KitchenController implements KitchenControllerOpenApi {

    private final KitchenFacade kitchenFacade;

    @Override
    @PostMapping
    public ResponseEntity<Object> open(@Valid @RequestBody OpenKitchenTicketRequest request) {
        return ResponseFactory.created(kitchenFacade.open(request.from()));
    }

    @Override
    @GetMapping
    public ResponseEntity<Object> queue(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(required = false) ProductionStatus status) {
        return ResponseFactory.ok(kitchenFacade.queue(new ListProductionQueueQuery(page, size, status)));
    }

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<Object> getById(@PathVariable UUID id) {
        return ResponseFactory.ok(kitchenFacade.getById(new GetKitchenTicketByIdQuery(id)));
    }

    @Override
    @GetMapping("/by-order/{orderId}")
    public ResponseEntity<Object> getByOrder(@PathVariable UUID orderId) {
        return ResponseFactory.ok(kitchenFacade.getByOrder(new GetKitchenTicketByOrderQuery(orderId)));
    }

    @Override
    @PostMapping("/{id}/start")
    public ResponseEntity<Object> start(@PathVariable UUID id) {
        return ResponseFactory.ok(kitchenFacade.start(new StartPreparationCommand(id)));
    }

    @Override
    @PostMapping("/{id}/ready")
    public ResponseEntity<Object> ready(@PathVariable UUID id) {
        return ResponseFactory.ok(kitchenFacade.ready(new MarkTicketReadyCommand(id)));
    }

    @Override
    @PostMapping("/{id}/cancel")
    public ResponseEntity<Object> cancel(@PathVariable UUID id) {
        return ResponseFactory.ok(kitchenFacade.cancel(new CancelKitchenTicketCommand(id)));
    }
}

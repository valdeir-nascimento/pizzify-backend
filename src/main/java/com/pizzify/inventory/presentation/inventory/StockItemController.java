package com.pizzify.inventory.presentation.inventory;

import com.pizzify.inventory.presentation.inventory.openapi.StockItemControllerOpenApi;
import com.pizzify.inventory.application.facade.StockItemLifecycleFacade;
import com.pizzify.inventory.application.facade.StockItemQueryFacade;
import com.pizzify.inventory.application.facade.StockItemRegistrationFacade;
import com.pizzify.inventory.application.facade.StockMovementFacade;
import com.pizzify.inventory.application.movement.list.ListMovementsQuery;
import com.pizzify.inventory.application.stockitem.activate.ActivateStockItemCommand;
import com.pizzify.inventory.application.stockitem.deactivate.DeactivateStockItemCommand;
import com.pizzify.inventory.application.stockitem.retrieve.get.GetStockItemByIdQuery;
import com.pizzify.inventory.application.stockitem.retrieve.list.ListStockItemsQuery;
import com.pizzify.inventory.application.stockitem.retrieve.lowstock.ListLowStockQuery;
import com.pizzify.inventory.domain.enums.MovementType;
import com.pizzify.inventory.domain.enums.StockItemStatus;
import com.pizzify.inventory.presentation.inventory.request.AdjustStockRequest;
import com.pizzify.inventory.presentation.inventory.request.CreateStockItemRequest;
import com.pizzify.inventory.presentation.inventory.request.RegisterMovementRequest;
import com.pizzify.inventory.presentation.inventory.request.UpdateStockItemRequest;
import com.pizzify.shared.presentation.ResponseFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.UUID;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/stock-items")
@RequiredArgsConstructor
public class StockItemController implements StockItemControllerOpenApi {

    private final StockItemRegistrationFacade stockItemRegistrationFacade;
    private final StockItemLifecycleFacade stockItemLifecycleFacade;
    private final StockItemQueryFacade stockItemQueryFacade;
    private final StockMovementFacade stockMovementFacade;

    @Override
    @PostMapping
    public ResponseEntity<Object> create(@Valid @RequestBody CreateStockItemRequest request) {
        return ResponseFactory.created(stockItemRegistrationFacade.create(request.from()));
    }

    @Override
    @GetMapping
    public ResponseEntity<Object> list(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(required = false) StockItemStatus status,
        @RequestParam(required = false) String name) {
        return ResponseFactory.ok(stockItemQueryFacade.list(new ListStockItemsQuery(page, size, status, name)));
    }

    @Override
    @GetMapping("/low-stock")
    public ResponseEntity<Object> listLowStock() {
        return ResponseFactory.ok(stockItemQueryFacade.listLowStock(new ListLowStockQuery()));
    }

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<Object> getById(@PathVariable UUID id) {
        return ResponseFactory.ok(stockItemQueryFacade.getById(new GetStockItemByIdQuery(id)));
    }

    @Override
    @PutMapping("/{id}")
    public ResponseEntity<Object> update(@PathVariable UUID id, @Valid @RequestBody UpdateStockItemRequest request) {
        return ResponseFactory.ok(stockItemRegistrationFacade.update(request.from(id)));
    }

    @Override
    @PostMapping("/{id}/activate")
    public ResponseEntity<Object> activate(@PathVariable UUID id) {
        return ResponseFactory.ok(stockItemLifecycleFacade.activate(new ActivateStockItemCommand(id)));
    }

    @Override
    @PostMapping("/{id}/deactivate")
    public ResponseEntity<Object> deactivate(@PathVariable UUID id) {
        return ResponseFactory.ok(stockItemLifecycleFacade.deactivate(new DeactivateStockItemCommand(id)));
    }

    @Override
    @PostMapping("/{id}/movements")
    public ResponseEntity<Object> registerMovement(
        @PathVariable UUID id, @Valid @RequestBody RegisterMovementRequest request) {
        return ResponseFactory.created(stockMovementFacade.registerMovement(request.from(id)));
    }

    @Override
    @PostMapping("/{id}/adjust")
    public ResponseEntity<Object> adjust(@PathVariable UUID id, @Valid @RequestBody AdjustStockRequest request) {
        return ResponseFactory.created(stockMovementFacade.adjust(request.from(id)));
    }

    @Override
    @GetMapping("/{id}/movements")
    public ResponseEntity<Object> listMovements(
        @PathVariable UUID id,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(required = false) MovementType type,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to) {
        return ResponseFactory.ok(
            stockMovementFacade.listMovements(new ListMovementsQuery(id, type, from, to, page, size)));
    }
}

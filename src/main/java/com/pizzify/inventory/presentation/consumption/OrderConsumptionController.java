package com.pizzify.inventory.presentation.consumption;

import com.pizzify.inventory.presentation.consumption.openapi.OrderConsumptionControllerOpenApi;
import com.pizzify.inventory.application.consumption.retrieve.getbyorder.GetConsumptionByOrderQuery;
import com.pizzify.inventory.application.facade.OrderConsumptionFacade;
import com.pizzify.inventory.presentation.consumption.request.RegisterConsumptionRequest;
import com.pizzify.shared.presentation.ResponseFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/order-consumptions")
@RequiredArgsConstructor
public class OrderConsumptionController implements OrderConsumptionControllerOpenApi {

    private final OrderConsumptionFacade orderConsumptionFacade;

    @Override
    @PostMapping
    public ResponseEntity<Object> register(@Valid @RequestBody RegisterConsumptionRequest request) {
        return ResponseFactory.created(orderConsumptionFacade.registerOrderConsumption(request.toCommand()));
    }

    @Override
    @GetMapping("/by-order/{orderId}")
    public ResponseEntity<Object> getByOrder(@PathVariable UUID orderId) {
        return ResponseFactory.ok(orderConsumptionFacade.getConsumptionByOrder(new GetConsumptionByOrderQuery(orderId)));
    }
}

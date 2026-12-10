package com.pizzify.delivery.presentation.courier;

import com.pizzify.delivery.presentation.courier.openapi.CourierControllerOpenApi;
import com.pizzify.delivery.application.courier.deactivate.DeactivateCourierCommand;
import com.pizzify.delivery.application.courier.get.GetCourierByIdQuery;
import com.pizzify.delivery.application.courier.list.ListCouriersQuery;
import com.pizzify.delivery.application.facade.CourierFacade;
import com.pizzify.delivery.presentation.courier.request.RegisterCourierRequest;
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
@RequestMapping("/api/v1/couriers")
@RequiredArgsConstructor
public class CourierController implements CourierControllerOpenApi {

    private final CourierFacade courierFacade;

    @Override
    @PostMapping
    public ResponseEntity<Object> register(@Valid @RequestBody RegisterCourierRequest request) {
        return ResponseFactory.created(courierFacade.register(request.from()));
    }

    @Override
    @GetMapping
    public ResponseEntity<Object> list(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size) {
        return ResponseFactory.ok(courierFacade.list(new ListCouriersQuery(page, size)));
    }

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<Object> getById(@PathVariable UUID id) {
        return ResponseFactory.ok(courierFacade.getById(new GetCourierByIdQuery(id)));
    }

    @Override
    @PostMapping("/{id}/deactivate")
    public ResponseEntity<Object> deactivate(@PathVariable UUID id) {
        return ResponseFactory.ok(courierFacade.deactivate(new DeactivateCourierCommand(id)));
    }
}

package com.pizzify.customer.presentation.customer;

import com.pizzify.customer.presentation.customer.openapi.CustomerControllerOpenApi;
import com.pizzify.customer.application.deactivate.DeactivateCustomerCommand;
import com.pizzify.customer.application.facade.CustomerFacade;
import com.pizzify.customer.application.retrieve.get.GetCustomerByIdQuery;
import com.pizzify.customer.application.retrieve.list.ListCustomersQuery;
import com.pizzify.customer.presentation.customer.request.CreateCustomerRequest;
import com.pizzify.customer.presentation.customer.request.UpdateCustomerRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

import static com.pizzify.shared.presentation.ResponseFactory.created;
import static com.pizzify.shared.presentation.ResponseFactory.noContent;
import static com.pizzify.shared.presentation.ResponseFactory.ok;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
public class CustomerController implements CustomerControllerOpenApi {

    private final CustomerFacade customerFacade;

    @Override
    @PostMapping
    public ResponseEntity<Object> create(@Valid @RequestBody CreateCustomerRequest request) {
        return created(customerFacade.create(request.from()));
    }

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<Object> getById(@PathVariable UUID id) {
        return ok(customerFacade.getById(new GetCustomerByIdQuery(id)));
    }

    @Override
    @GetMapping
    public ResponseEntity<Object> list(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size) {
        return ok(customerFacade.list(new ListCustomersQuery(page, size)));
    }

    @Override
    @PutMapping("/{id}")
    public ResponseEntity<Object> update(@PathVariable UUID id, @Valid @RequestBody UpdateCustomerRequest request) {
        return ok(customerFacade.update(request.from(id)));
    }

    @Override
    @DeleteMapping("/{id}")
    public ResponseEntity<Object> deactivate(@PathVariable UUID id) {
        return noContent(customerFacade.deactivate(new DeactivateCustomerCommand(id)));
    }
}

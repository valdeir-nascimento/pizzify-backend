package com.pizzify.customer.presentation.customer;

import com.pizzify.customer.application.deactivate.DeactivateCustomerCommand;
import com.pizzify.customer.application.facade.CustomerFacade;
import com.pizzify.customer.application.get.GetCustomerByIdQuery;
import com.pizzify.customer.application.list.ListCustomersQuery;
import com.pizzify.customer.presentation.customer.request.CreateCustomerRequest;
import com.pizzify.customer.presentation.customer.request.UpdateCustomerRequest;
import com.pizzify.customer.presentation.handler.ResultToResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerFacade customerFacade;

    @PostMapping
    public ResponseEntity<Object> create(@RequestBody CreateCustomerRequest request) {
        return ResultToResponse.toResponse(
            customerFacade.create(request.from()), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Object> getById(@PathVariable UUID id) {
        return ResultToResponse.toResponse(
            customerFacade.getById(new GetCustomerByIdQuery(id)), HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<Object> list(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size) {
        return ResultToResponse.toResponse(customerFacade.list(new ListCustomersQuery(page, size)), HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Object> update(@PathVariable UUID id, @RequestBody UpdateCustomerRequest request) {
        return ResultToResponse.toResponse(
            customerFacade.update(request.from(id)), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Object> deactivate(@PathVariable UUID id) {
        return ResultToResponse.toResponse(
            customerFacade.deactivate(new DeactivateCustomerCommand(id)), HttpStatus.NO_CONTENT);
    }
}

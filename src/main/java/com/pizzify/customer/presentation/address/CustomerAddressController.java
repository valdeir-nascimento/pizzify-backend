package com.pizzify.customer.presentation.address;

import com.pizzify.customer.presentation.address.openapi.CustomerAddressControllerOpenApi;
import com.pizzify.customer.application.address.add.AddAddressCommand;
import com.pizzify.customer.application.address.facade.CustomerAddressFacade;
import com.pizzify.customer.application.address.retrieve.get.GetAddressQuery;
import com.pizzify.customer.application.address.retrieve.list.ListAddressesQuery;
import com.pizzify.customer.application.address.remove.RemoveAddressCommand;
import com.pizzify.customer.application.address.setdefault.SetDefaultAddressCommand;
import com.pizzify.customer.application.address.update.UpdateAddressCommand;
import com.pizzify.customer.presentation.customer.request.AddressRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

import static com.pizzify.shared.presentation.ResponseFactory.created;
import static com.pizzify.shared.presentation.ResponseFactory.noContent;
import static com.pizzify.shared.presentation.ResponseFactory.ok;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/customers/{customerId}/addresses")
@RequiredArgsConstructor
public class CustomerAddressController implements CustomerAddressControllerOpenApi {

    private final CustomerAddressFacade customerAddressFacade;

    @Override
    @PostMapping
    public ResponseEntity<Object> add(@PathVariable UUID customerId, @Valid @RequestBody AddressRequest request) {
        return created(customerAddressFacade.add(new AddAddressCommand(customerId, request.from())));
    }

    @Override
    @GetMapping
    public ResponseEntity<Object> list(@PathVariable UUID customerId) {
        return ok(customerAddressFacade.list(new ListAddressesQuery(customerId)));
    }

    @Override
    @GetMapping("/{addressId}")
    public ResponseEntity<Object> get(@PathVariable UUID customerId, @PathVariable UUID addressId) {
        return ok(customerAddressFacade.get(new GetAddressQuery(customerId, addressId)));
    }

    @Override
    @PutMapping("/{addressId}")
    public ResponseEntity<Object> update(
        @PathVariable UUID customerId, @PathVariable UUID addressId, @Valid @RequestBody AddressRequest request) {
        return ok(customerAddressFacade.update(new UpdateAddressCommand(customerId, addressId, request.from())));
    }

    @Override
    @DeleteMapping("/{addressId}")
    public ResponseEntity<Object> remove(@PathVariable UUID customerId, @PathVariable UUID addressId) {
        return noContent(customerAddressFacade.remove(new RemoveAddressCommand(customerId, addressId)));
    }

    @Override
    @PutMapping("/{addressId}/default")
    public ResponseEntity<Object> setDefault(@PathVariable UUID customerId, @PathVariable UUID addressId) {
        return ok(customerAddressFacade.setDefault(new SetDefaultAddressCommand(customerId, addressId)));
    }
}

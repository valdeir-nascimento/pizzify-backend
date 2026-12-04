package com.pizzify.customer.presentation.address;

import com.pizzify.customer.application.address.add.AddAddressCommand;
import com.pizzify.customer.application.address.facade.CustomerAddressFacade;
import com.pizzify.customer.application.address.get.GetAddressQuery;
import com.pizzify.customer.application.address.list.ListAddressesQuery;
import com.pizzify.customer.application.address.remove.RemoveAddressCommand;
import com.pizzify.customer.application.address.setdefault.SetDefaultAddressCommand;
import com.pizzify.customer.application.address.update.UpdateAddressCommand;
import com.pizzify.customer.presentation.customer.request.AddressRequest;
import com.pizzify.customer.presentation.handler.ResultToResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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

@RestController
@RequestMapping("/api/v1/customers/{customerId}/addresses")
@RequiredArgsConstructor
public class CustomerAddressController {

    private final CustomerAddressFacade customerAddressFacade;

    @PostMapping
    public ResponseEntity<Object> add(@PathVariable UUID customerId, @RequestBody AddressRequest request) {
        return ResultToResponse.toResponse(
            customerAddressFacade.add(new AddAddressCommand(customerId, request.from())), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<Object> list(@PathVariable UUID customerId) {
        return ResultToResponse.toResponse(
            customerAddressFacade.list(new ListAddressesQuery(customerId)), HttpStatus.OK);
    }

    @GetMapping("/{addressId}")
    public ResponseEntity<Object> get(@PathVariable UUID customerId, @PathVariable UUID addressId) {
        return ResultToResponse.toResponse(
            customerAddressFacade.get(new GetAddressQuery(customerId, addressId)), HttpStatus.OK);
    }

    @PutMapping("/{addressId}")
    public ResponseEntity<Object> update(
        @PathVariable UUID customerId, @PathVariable UUID addressId, @RequestBody AddressRequest request) {
        return ResultToResponse.toResponse(
            customerAddressFacade.update(new UpdateAddressCommand(customerId, addressId, request.from())), HttpStatus.OK);
    }

    @DeleteMapping("/{addressId}")
    public ResponseEntity<Object> remove(@PathVariable UUID customerId, @PathVariable UUID addressId) {
        return ResultToResponse.toResponse(
            customerAddressFacade.remove(new RemoveAddressCommand(customerId, addressId)), HttpStatus.NO_CONTENT);
    }

    @PutMapping("/{addressId}/default")
    public ResponseEntity<Object> setDefault(@PathVariable UUID customerId, @PathVariable UUID addressId) {
        return ResultToResponse.toResponse(
            customerAddressFacade.setDefault(new SetDefaultAddressCommand(customerId, addressId)), HttpStatus.OK);
    }
}

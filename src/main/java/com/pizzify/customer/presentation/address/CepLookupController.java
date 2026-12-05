package com.pizzify.customer.presentation.address;

import com.pizzify.customer.application.address.facade.CustomerAddressFacade;
import com.pizzify.customer.application.address.lookup.LookupAddressByCepQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pizzify.shared.presentation.ResponseFactory;

@RestController
@RequestMapping("/api/v1/cep")
@RequiredArgsConstructor
public class CepLookupController {

    private final CustomerAddressFacade customerAddressFacade;

    @GetMapping("/{cep}")
    public ResponseEntity<Object> lookup(@PathVariable String cep) {
        return ResponseFactory.ok(customerAddressFacade.lookupByCep(new LookupAddressByCepQuery(cep)));
    }
}

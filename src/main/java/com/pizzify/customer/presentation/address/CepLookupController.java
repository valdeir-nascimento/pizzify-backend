package com.pizzify.customer.presentation.address;

import com.pizzify.customer.application.address.facade.CustomerAddressFacade;
import com.pizzify.customer.application.address.lookup.LookupAddressByCepQuery;
import com.pizzify.customer.presentation.handler.ResultToResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Consulta de CEP para preenchimento automático de endereço. Recurso de topo porque dados de CEP são
 * postais/globais (não pertencem a um cliente). Mapeia 200 (achado) / 422 (formato inválido) /
 * 404 (não encontrado) / 503 (fonte indisponível) via {@link ResultToResponse}.
 */
@RestController
@RequestMapping("/api/v1/cep")
@RequiredArgsConstructor
public class CepLookupController {

    private final CustomerAddressFacade customerAddressFacade;

    @GetMapping("/{cep}")
    public ResponseEntity<Object> lookup(@PathVariable String cep) {
        return ResultToResponse.toResponse(
            customerAddressFacade.lookupByCep(new LookupAddressByCepQuery(cep)), HttpStatus.OK);
    }
}

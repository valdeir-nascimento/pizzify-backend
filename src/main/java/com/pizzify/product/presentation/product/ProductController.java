package com.pizzify.product.presentation.product;

import com.pizzify.product.application.deactivate.DeactivateProductCommand;
import com.pizzify.product.application.facade.ProductFacade;
import com.pizzify.product.application.get.GetProductByIdQuery;
import com.pizzify.product.application.list.ListProductsQuery;
import com.pizzify.product.application.reactivate.ReactivateProductCommand;
import com.pizzify.product.domain.enums.ProductAvailability;
import com.pizzify.product.presentation.product.request.CreateProductRequest;
import com.pizzify.product.presentation.product.request.UpdateProductRequest;
import com.pizzify.shared.presentation.ResultToResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductFacade productFacade;

    @PostMapping
    public ResponseEntity<Object> create(@RequestBody CreateProductRequest request) {
        return ResultToResponse.toResponse(productFacade.create(request.from()), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Object> getById(@PathVariable UUID id) {
        return ResultToResponse.toResponse(productFacade.getById(new GetProductByIdQuery(id)), HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<Object> list(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(required = false) UUID categoryId,
        @RequestParam(required = false) ProductAvailability availability) {
        return ResultToResponse.toResponse(
            productFacade.list(new ListProductsQuery(page, size, categoryId, availability)), HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Object> update(@PathVariable UUID id, @RequestBody UpdateProductRequest request) {
        return ResultToResponse.toResponse(productFacade.update(request.from(id)), HttpStatus.OK);
    }

    @PostMapping("/{id}/deactivate")
    public ResponseEntity<Object> deactivate(@PathVariable UUID id) {
        return ResultToResponse.toResponse(productFacade.deactivate(new DeactivateProductCommand(id)), HttpStatus.OK);
    }

    @PostMapping("/{id}/reactivate")
    public ResponseEntity<Object> reactivate(@PathVariable UUID id) {
        return ResultToResponse.toResponse(productFacade.reactivate(new ReactivateProductCommand(id)), HttpStatus.OK);
    }
}

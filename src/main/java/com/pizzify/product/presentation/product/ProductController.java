package com.pizzify.product.presentation.product;

import com.pizzify.product.presentation.product.openapi.ProductControllerOpenApi;
import com.pizzify.product.application.deactivate.DeactivateProductCommand;
import com.pizzify.product.application.facade.ProductFacade;
import com.pizzify.product.application.retrieve.get.GetProductByIdQuery;
import com.pizzify.product.application.retrieve.list.ListProductsQuery;
import com.pizzify.product.application.reactivate.ReactivateProductCommand;
import com.pizzify.product.domain.enums.ProductAvailability;
import com.pizzify.product.presentation.product.request.CreateProductRequest;
import com.pizzify.product.presentation.product.request.UpdateProductRequest;
import lombok.RequiredArgsConstructor;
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

import static com.pizzify.shared.presentation.ResponseFactory.created;
import static com.pizzify.shared.presentation.ResponseFactory.ok;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController implements ProductControllerOpenApi {

    private final ProductFacade productFacade;

    @Override
    @PostMapping
    public ResponseEntity<Object> create(@Valid @RequestBody CreateProductRequest request) {
        return created(productFacade.create(request.from()));
    }

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<Object> getById(@PathVariable UUID id) {
        return ok(productFacade.getById(new GetProductByIdQuery(id)));
    }

    @Override
    @GetMapping
    public ResponseEntity<Object> list(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(required = false) UUID categoryId,
        @RequestParam(required = false) ProductAvailability availability) {
        return ok(productFacade.list(new ListProductsQuery(page, size, categoryId, availability)));
    }

    @Override
    @PutMapping("/{id}")
    public ResponseEntity<Object> update(@PathVariable UUID id, @Valid @RequestBody UpdateProductRequest request) {
        return ok(productFacade.update(request.from(id)));
    }

    @Override
    @PostMapping("/{id}/deactivate")
    public ResponseEntity<Object> deactivate(@PathVariable UUID id) {
        return ok(productFacade.deactivate(new DeactivateProductCommand(id)));
    }

    @Override
    @PostMapping("/{id}/reactivate")
    public ResponseEntity<Object> reactivate(@PathVariable UUID id) {
        return ok(productFacade.reactivate(new ReactivateProductCommand(id)));
    }
}

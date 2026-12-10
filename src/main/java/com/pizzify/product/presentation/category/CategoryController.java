package com.pizzify.product.presentation.category;

import com.pizzify.product.presentation.category.openapi.CategoryControllerOpenApi;
import com.pizzify.product.application.category.deactivate.DeactivateCategoryCommand;
import com.pizzify.product.application.category.retrieve.get.GetCategoryByIdQuery;
import com.pizzify.product.application.category.retrieve.list.ListCategoriesQuery;
import com.pizzify.product.application.category.reactivate.ReactivateCategoryCommand;
import com.pizzify.product.application.facade.CategoryFacade;
import com.pizzify.product.domain.enums.CategoryStatus;
import com.pizzify.product.presentation.category.request.CreateCategoryRequest;
import com.pizzify.product.presentation.category.request.UpdateCategoryRequest;
import com.pizzify.shared.presentation.ResponseFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
public class CategoryController implements CategoryControllerOpenApi {

    private final CategoryFacade categoryFacade;

    @Override
    @PostMapping
    public ResponseEntity<Object> create(@Valid @RequestBody CreateCategoryRequest request) {
        return ResponseFactory.created(categoryFacade.create(request.from()));
    }

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<Object> getById(@PathVariable UUID id) {
        return ResponseFactory.ok(categoryFacade.getById(new GetCategoryByIdQuery(id)));
    }

    @Override
    @GetMapping
    public ResponseEntity<Object> list(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(required = false) CategoryStatus status) {
        return ResponseFactory.ok(categoryFacade.list(new ListCategoriesQuery(page, size, status)));
    }

    @Override
    @PutMapping("/{id}")
    public ResponseEntity<Object> update(@PathVariable UUID id, @Valid @RequestBody UpdateCategoryRequest request) {
        return ResponseFactory.ok(categoryFacade.update(request.from(id)));
    }

    @Override
    @PostMapping("/{id}/deactivate")
    public ResponseEntity<Object> deactivate(@PathVariable UUID id) {
        return ResponseFactory.ok(categoryFacade.deactivate(new DeactivateCategoryCommand(id)));
    }

    @Override
    @PostMapping("/{id}/reactivate")
    public ResponseEntity<Object> reactivate(@PathVariable UUID id) {
        return ResponseFactory.ok(categoryFacade.reactivate(new ReactivateCategoryCommand(id)));
    }
}

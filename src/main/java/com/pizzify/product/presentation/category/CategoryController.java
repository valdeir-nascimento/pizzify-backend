package com.pizzify.product.presentation.category;

import com.pizzify.product.application.category.deactivate.DeactivateCategoryCommand;
import com.pizzify.product.application.category.get.GetCategoryByIdQuery;
import com.pizzify.product.application.category.list.ListCategoriesQuery;
import com.pizzify.product.application.category.reactivate.ReactivateCategoryCommand;
import com.pizzify.product.application.facade.CategoryFacade;
import com.pizzify.product.domain.enums.CategoryStatus;
import com.pizzify.product.presentation.category.request.CreateCategoryRequest;
import com.pizzify.product.presentation.category.request.UpdateCategoryRequest;
import com.pizzify.shared.presentation.ResultToResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryFacade categoryFacade;

    @PostMapping
    public ResponseEntity<Object> create(@RequestBody CreateCategoryRequest request) {
        return ResultToResponse.toResponse(categoryFacade.create(request.from()), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Object> getById(@PathVariable UUID id) {
        return ResultToResponse.toResponse(categoryFacade.getById(new GetCategoryByIdQuery(id)), HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<Object> list(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(required = false) CategoryStatus status) {
        return ResultToResponse.toResponse(
            categoryFacade.list(new ListCategoriesQuery(page, size, status)), HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Object> update(@PathVariable UUID id, @RequestBody UpdateCategoryRequest request) {
        return ResultToResponse.toResponse(categoryFacade.update(request.from(id)), HttpStatus.OK);
    }

    @PostMapping("/{id}/deactivate")
    public ResponseEntity<Object> deactivate(@PathVariable UUID id) {
        return ResultToResponse.toResponse(
            categoryFacade.deactivate(new DeactivateCategoryCommand(id)), HttpStatus.OK);
    }

    @PostMapping("/{id}/reactivate")
    public ResponseEntity<Object> reactivate(@PathVariable UUID id) {
        return ResultToResponse.toResponse(
            categoryFacade.reactivate(new ReactivateCategoryCommand(id)), HttpStatus.OK);
    }
}

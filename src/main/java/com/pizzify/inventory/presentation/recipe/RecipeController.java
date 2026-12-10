package com.pizzify.inventory.presentation.recipe;

import com.pizzify.inventory.presentation.recipe.openapi.RecipeControllerOpenApi;
import com.pizzify.inventory.application.facade.RecipeFacade;
import com.pizzify.inventory.application.recipe.retrieve.get.GetRecipeByProductQuery;
import com.pizzify.inventory.presentation.recipe.request.DefineRecipeRequest;
import com.pizzify.shared.presentation.ResponseFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/recipes")
@RequiredArgsConstructor
public class RecipeController implements RecipeControllerOpenApi {

    private final RecipeFacade recipeFacade;

    @Override
    @PutMapping("/{productId}")
    public ResponseEntity<Object> define(@PathVariable UUID productId, @Valid @RequestBody DefineRecipeRequest request) {
        return ResponseFactory.ok(recipeFacade.defineRecipe(request.from(productId)));
    }

    @Override
    @GetMapping("/{productId}")
    public ResponseEntity<Object> getByProduct(@PathVariable UUID productId) {
        return ResponseFactory.ok(recipeFacade.getRecipeByProduct(new GetRecipeByProductQuery(productId)));
    }
}

package com.pizzify.inventory.presentation;

import com.pizzify.inventory.application.common.InventoryRefusals;
import com.pizzify.inventory.application.common.RecipeResponse;
import com.pizzify.inventory.application.facade.RecipeFacade;
import com.pizzify.inventory.domain.enums.InventoryErrorCodes;
import com.pizzify.inventory.presentation.recipe.RecipeController;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.validation.ErrorMessage;
import com.pizzify.shared.domain.validation.handler.Notification;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RecipeController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("RecipeController")
class RecipeControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    RecipeFacade inventoryFacade;

    private String payload(final UUID stockItemId) {
        return """
            {"items":[{"stockItemId":"%s","quantityPerUnit":0.200}]}
            """.formatted(stockItemId);
    }

    private RecipeResponse recipeResponse(final UUID productId, final UUID stockItemId) {
        return new RecipeResponse(UUID.randomUUID(), productId,
            List.of(new RecipeResponse.Item(stockItemId, new BigDecimal("0.200"))));
    }

    @Test
    @DisplayName("200 when defining a recipe")
    void givenValidBody_whenDefining_thenReturn200() throws Exception {
        final UUID productId = UUID.randomUUID();
        final UUID stockItemId = UUID.randomUUID();
        when(inventoryFacade.defineRecipe(any())).thenReturn(Result.success(recipeResponse(productId, stockItemId)));

        mockMvc.perform(put("/api/v1/recipes/{productId}", productId)
                .contentType(MediaType.APPLICATION_JSON).content(payload(stockItemId)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.productId").value(productId.toString()))
            .andExpect(jsonPath("$.items.length()").value(1));
    }

    @Test
    @DisplayName("422 when the product does not exist")
    void givenMissingProduct_whenDefining_thenReturn422() throws Exception {
        final Notification notification = Notification.create();
        notification.append(ErrorMessage.of(
            InventoryErrorCodes.INVENTORY_RECIPE_PRODUCT_NOT_FOUND, "Produto não existe.", "productId"));
        when(inventoryFacade.defineRecipe(any())).thenReturn(Result.failure(InventoryRefusals.from(notification)));

        mockMvc.perform(put("/api/v1/recipes/{productId}", UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON).content(payload(UUID.randomUUID())))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.errors[0].field").value("productId"));
    }

    @Test
    @DisplayName("200 when getting an existing recipe")
    void givenExistingRecipe_whenGetting_thenReturn200() throws Exception {
        final UUID productId = UUID.randomUUID();
        when(inventoryFacade.getRecipeByProduct(any()))
            .thenReturn(Result.success(recipeResponse(productId, UUID.randomUUID())));

        mockMvc.perform(get("/api/v1/recipes/{productId}", productId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.productId").value(productId.toString()));
    }

    @Test
    @DisplayName("404 when the recipe does not exist")
    void givenMissingRecipe_whenGetting_thenReturn404() throws Exception {
        when(inventoryFacade.getRecipeByProduct(any())).thenReturn(Result.failure(InventoryRefusals.recipeNotFound()));

        mockMvc.perform(get("/api/v1/recipes/{productId}", UUID.randomUUID()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.errors[0].code").value(InventoryErrorCodes.INVENTORY_RECIPE_NOT_FOUND.code()));
    }
}

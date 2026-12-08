package com.pizzify.product.presentation;

import com.pizzify.product.application.common.CatalogRefusals;
import com.pizzify.product.application.common.CategoryResponse;
import com.pizzify.product.application.facade.CategoryFacade;
import com.pizzify.product.domain.enums.CatalogErrorCodes;
import com.pizzify.product.presentation.category.CategoryController;
import com.pizzify.shared.application.PageResult;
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

import java.util.List;
import java.util.UUID;

import static com.pizzify.product.support.CategoryTestDataBuilder.aCategory;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CategoryController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("CategoryController")
class CategoryControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    CategoryFacade categoryFacade;

    private CategoryResponse sampleResponse() {
        return aCategory().withName("Pizzas").buildResponse();
    }

    private Notification notificationWith(CatalogErrorCodes code, String message, String field) {
        Notification notification = Notification.create();
        notification.append(ErrorMessage.of(code, message, field));
        return notification;
    }

    @Test
    @DisplayName("201 when creating a category")
    void givenValidBody_whenCreating_thenReturn201() throws Exception {
        when(categoryFacade.create(any())).thenReturn(Result.success(sampleResponse()));

        mockMvc.perform(post("/api/v1/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Pizzas\"}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.name").value("Pizzas"))
            .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    @DisplayName("200 when getting a category by id")
    void givenExisting_whenGet_thenReturn200() throws Exception {
        when(categoryFacade.getById(any())).thenReturn(Result.success(sampleResponse()));

        mockMvc.perform(get("/api/v1/categories/{id}", UUID.randomUUID()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Pizzas"));
    }

    @Test
    @DisplayName("200 with a page when listing categories")
    void whenListing_thenReturn200WithPage() throws Exception {
        when(categoryFacade.list(any()))
            .thenReturn(Result.success(PageResult.of(List.of(sampleResponse()), 0, 20, 1)));

        mockMvc.perform(get("/api/v1/categories"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.length()").value(1))
            .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @DisplayName("200 when updating a category")
    void givenValidBody_whenUpdating_thenReturn200() throws Exception {
        when(categoryFacade.update(any())).thenReturn(Result.success(sampleResponse()));

        mockMvc.perform(put("/api/v1/categories/{id}", UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Bebidas\"}"))
            .andExpect(status().isOk());
    }

    @Test
    @DisplayName("200 when deactivating a category")
    void whenDeactivating_thenReturn200() throws Exception {
        when(categoryFacade.deactivate(any())).thenReturn(Result.success(sampleResponse()));

        mockMvc.perform(post("/api/v1/categories/{id}/deactivate", UUID.randomUUID()))
            .andExpect(status().isOk());
    }

    @Test
    @DisplayName("200 when reactivating a category")
    void whenReactivating_thenReturn200() throws Exception {
        when(categoryFacade.reactivate(any())).thenReturn(Result.success(sampleResponse()));

        mockMvc.perform(post("/api/v1/categories/{id}/reactivate", UUID.randomUUID()))
            .andExpect(status().isOk());
    }

    @Test
    @DisplayName("404 when the category is not found")
    void givenMissing_whenGet_thenReturn404() throws Exception {
        when(categoryFacade.getById(any())).thenReturn(Result.failure(CatalogRefusals.categoryNotFound()));

        mockMvc.perform(get("/api/v1/categories/{id}", UUID.randomUUID()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.errors[0].code").value(CatalogErrorCodes.CATEGORY_NOT_FOUND.code()));
    }

    @Test
    @DisplayName("409 when the name is duplicated")
    void givenDuplicatedName_whenCreating_thenReturn409() throws Exception {
        Notification notification =
            notificationWith(CatalogErrorCodes.CATEGORY_NAME_DUPLICATED, "Já existe uma categoria com esse nome.", "name");
        when(categoryFacade.create(any())).thenReturn(Result.failure(CatalogRefusals.from(notification)));

        mockMvc.perform(post("/api/v1/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Pizzas\"}"))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.errors[0].code").value(CatalogErrorCodes.CATEGORY_NAME_DUPLICATED.code()));
    }

    @Test
    @DisplayName("409 when the category has products on deactivation")
    void givenCategoryWithProducts_whenDeactivating_thenReturn409() throws Exception {
        Notification notification =
            notificationWith(CatalogErrorCodes.CATEGORY_HAS_PRODUCTS, "A categoria tem produtos.", null);
        when(categoryFacade.deactivate(any())).thenReturn(Result.failure(CatalogRefusals.from(notification)));

        mockMvc.perform(post("/api/v1/categories/{id}/deactivate", UUID.randomUUID()))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.errors[0].code").value(CatalogErrorCodes.CATEGORY_HAS_PRODUCTS.code()));
    }

    @Test
    @DisplayName("422 with the offending field when validation fails")
    void givenInvalidName_whenCreating_thenReturn422() throws Exception {
        Notification notification =
            notificationWith(CatalogErrorCodes.CATEGORY_NAME_REQUIRED, "O nome é obrigatório.", "name");
        when(categoryFacade.create(any())).thenReturn(Result.failure(CatalogRefusals.from(notification)));

        mockMvc.perform(post("/api/v1/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"\"}"))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.errors[0].field").value("name"));
    }
}

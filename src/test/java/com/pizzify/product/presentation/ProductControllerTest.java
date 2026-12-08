package com.pizzify.product.presentation;

import com.pizzify.product.application.common.ProductResponse;
import com.pizzify.product.application.facade.ProductFacade;
import com.pizzify.product.domain.enums.CatalogErrorCodes;
import com.pizzify.product.presentation.product.ProductController;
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

import static com.pizzify.product.application.common.CatalogRefusals.from;
import static com.pizzify.product.support.ProductTestDataBuilder.aProduct;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("ProductController")
class ProductControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    ProductFacade productFacade;

    private String payload() {
        return """
            {"name":"Marguerita","description":"Clássica","categoryId":"%s","price":39.90}
            """.formatted(UUID.randomUUID());
    }

    private Notification notificationWith(CatalogErrorCodes code, String message, String field) {
        Notification notification = Notification.create();
        notification.append(ErrorMessage.of(code, message, field));
        return notification;
    }

    @Test
    @DisplayName("201 when creating a product")
    void givenValidBody_whenCreating_thenReturn201() throws Exception {
        ProductResponse response = aProduct().withName("Marguerita").buildResponse();
        when(productFacade.create(any())).thenReturn(Result.success(response));

        mockMvc.perform(post("/api/v1/products").contentType(MediaType.APPLICATION_JSON).content(payload()))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.name").value("Marguerita"))
            .andExpect(jsonPath("$.availability").value("AVAILABLE"))
            .andExpect(jsonPath("$.price").value(39.90));
    }

    @Test
    @DisplayName("409 when the product name is duplicated in the category")
    void givenDuplicatedName_whenCreating_thenReturn409() throws Exception {
        when(productFacade.create(any())).thenReturn(Result.failure(
            from(notificationWith(CatalogErrorCodes.PRODUCT_NAME_DUPLICATED, "Nome duplicado.", "name"))));

        mockMvc.perform(post("/api/v1/products").contentType(MediaType.APPLICATION_JSON).content(payload()))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.errors[0].code").value(CatalogErrorCodes.PRODUCT_NAME_DUPLICATED.code()));
    }

    @Test
    @DisplayName("422 when the price is invalid")
    void givenInvalidPrice_whenCreating_thenReturn422() throws Exception {
        when(productFacade.create(any())).thenReturn(Result.failure(
            from(notificationWith(CatalogErrorCodes.PRODUCT_PRICE_INVALID, "Preço inválido.", "price"))));

        mockMvc.perform(post("/api/v1/products").contentType(MediaType.APPLICATION_JSON).content(payload()))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.errors[0].field").value("price"));
    }

    @Test
    @DisplayName("422 when the category is inexistent or inactive")
    void givenInvalidCategory_whenCreating_thenReturn422() throws Exception {
        when(productFacade.create(any())).thenReturn(Result.failure(
            from(notificationWith(CatalogErrorCodes.PRODUCT_CATEGORY_INVALID, "Categoria inválida.", "categoryId"))));

        mockMvc.perform(post("/api/v1/products").contentType(MediaType.APPLICATION_JSON).content(payload()))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.errors[0].field").value("categoryId"));
    }

    @Test
    @DisplayName("422 accumulating multiple validation errors")
    void givenMultipleInvalidFields_whenCreating_thenReturn422WithAllErrors() throws Exception {
        Notification notification = Notification.create();
        notification.append(ErrorMessage.of(CatalogErrorCodes.PRODUCT_NAME_REQUIRED, "Nome obrigatório.", "name"));
        notification.append(ErrorMessage.of(CatalogErrorCodes.PRODUCT_PRICE_REQUIRED, "Preço obrigatório.", "price"));
        when(productFacade.create(any())).thenReturn(Result.failure(from(notification)));

        mockMvc.perform(post("/api/v1/products").contentType(MediaType.APPLICATION_JSON).content(payload()))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.errors.length()", greaterThanOrEqualTo(2)));
    }

    @Test
    @DisplayName("200 when getting an existing product by id")
    void givenExistingProduct_whenGettingById_thenReturn200() throws Exception {
        ProductResponse response = aProduct().withName("Marguerita").buildResponse();
        when(productFacade.getById(any())).thenReturn(Result.success(response));

        mockMvc.perform(get("/api/v1/products/{id}", UUID.randomUUID()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Marguerita"));
    }

    @Test
    @DisplayName("404 when the product does not exist")
    void givenMissingProduct_whenGettingById_thenReturn404() throws Exception {
        when(productFacade.getById(any())).thenReturn(Result.failure(
            from(notificationWith(CatalogErrorCodes.PRODUCT_NOT_FOUND, "Produto não encontrado.", null))));

        mockMvc.perform(get("/api/v1/products/{id}", UUID.randomUUID()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.errors[0].code").value(CatalogErrorCodes.PRODUCT_NOT_FOUND.code()));
    }

    @Test
    @DisplayName("200 when listing products with category and availability filters")
    void givenFilters_whenListing_thenReturn200() throws Exception {
        ProductResponse response = aProduct().withName("Marguerita").buildResponse();
        when(productFacade.list(any()))
            .thenReturn(Result.success(PageResult.of(List.of(response), 0, 20, 1)));

        mockMvc.perform(get("/api/v1/products")
                .param("categoryId", UUID.randomUUID().toString())
                .param("availability", "AVAILABLE"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.length()").value(1))
            .andExpect(jsonPath("$.content[0].name").value("Marguerita"))
            .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @DisplayName("200 when updating a product")
    void givenValidBody_whenUpdating_thenReturn200() throws Exception {
        ProductResponse response = aProduct().withName("Marguerita Especial").buildResponse();
        when(productFacade.update(any())).thenReturn(Result.success(response));

        mockMvc.perform(put("/api/v1/products/{id}", UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON).content(payload()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Marguerita Especial"));
    }

    @Test
    @DisplayName("404 when updating an inexistent product")
    void givenMissingProduct_whenUpdating_thenReturn404() throws Exception {
        when(productFacade.update(any())).thenReturn(Result.failure(
            from(notificationWith(CatalogErrorCodes.PRODUCT_NOT_FOUND, "Produto não encontrado.", null))));

        mockMvc.perform(put("/api/v1/products/{id}", UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON).content(payload()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.errors[0].code").value(CatalogErrorCodes.PRODUCT_NOT_FOUND.code()));
    }

    @Test
    @DisplayName("409 when updating to a name duplicated in the category")
    void givenDuplicatedName_whenUpdating_thenReturn409() throws Exception {
        when(productFacade.update(any())).thenReturn(Result.failure(
            from(notificationWith(CatalogErrorCodes.PRODUCT_NAME_DUPLICATED, "Nome duplicado.", "name"))));

        mockMvc.perform(put("/api/v1/products/{id}", UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON).content(payload()))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.errors[0].code").value(CatalogErrorCodes.PRODUCT_NAME_DUPLICATED.code()));
    }

    @Test
    @DisplayName("422 when updating with an invalid price")
    void givenInvalidPrice_whenUpdating_thenReturn422() throws Exception {
        when(productFacade.update(any())).thenReturn(Result.failure(
            from(notificationWith(CatalogErrorCodes.PRODUCT_PRICE_INVALID, "Preço inválido.", "price"))));

        mockMvc.perform(put("/api/v1/products/{id}", UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON).content(payload()))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.errors[0].field").value("price"));
    }

    @Test
    @DisplayName("200 when deactivating a product")
    void givenAvailableProduct_whenDeactivating_thenReturn200() throws Exception {
        ProductResponse response = aProduct().unavailable().buildResponse();
        when(productFacade.deactivate(any())).thenReturn(Result.success(response));

        mockMvc.perform(post("/api/v1/products/{id}/deactivate", UUID.randomUUID()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.availability").value("UNAVAILABLE"));
    }

    @Test
    @DisplayName("409 when deactivating an already unavailable product")
    void givenUnavailableProduct_whenDeactivating_thenReturn409() throws Exception {
        when(productFacade.deactivate(any())).thenReturn(Result.failure(
            from(notificationWith(CatalogErrorCodes.PRODUCT_ALREADY_UNAVAILABLE, "Já indisponível.", null))));

        mockMvc.perform(post("/api/v1/products/{id}/deactivate", UUID.randomUUID()))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.errors[0].code").value(CatalogErrorCodes.PRODUCT_ALREADY_UNAVAILABLE.code()));
    }

    @Test
    @DisplayName("404 when deactivating an inexistent product")
    void givenMissingProduct_whenDeactivating_thenReturn404() throws Exception {
        when(productFacade.deactivate(any())).thenReturn(Result.failure(
            from(notificationWith(CatalogErrorCodes.PRODUCT_NOT_FOUND, "Produto não encontrado.", null))));

        mockMvc.perform(post("/api/v1/products/{id}/deactivate", UUID.randomUUID()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.errors[0].code").value(CatalogErrorCodes.PRODUCT_NOT_FOUND.code()));
    }

    @Test
    @DisplayName("200 when reactivating a product")
    void givenUnavailableProduct_whenReactivating_thenReturn200() throws Exception {
        ProductResponse response = aProduct().available().buildResponse();
        when(productFacade.reactivate(any())).thenReturn(Result.success(response));

        mockMvc.perform(post("/api/v1/products/{id}/reactivate", UUID.randomUUID()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.availability").value("AVAILABLE"));
    }

    @Test
    @DisplayName("409 when reactivating an already available product")
    void givenAvailableProduct_whenReactivating_thenReturn409() throws Exception {
        when(productFacade.reactivate(any())).thenReturn(Result.failure(
            from(notificationWith(CatalogErrorCodes.PRODUCT_ALREADY_AVAILABLE, "Já disponível.", null))));

        mockMvc.perform(post("/api/v1/products/{id}/reactivate", UUID.randomUUID()))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.errors[0].code").value(CatalogErrorCodes.PRODUCT_ALREADY_AVAILABLE.code()));
    }

    @Test
    @DisplayName("404 when reactivating an inexistent product")
    void givenMissingProduct_whenReactivating_thenReturn404() throws Exception {
        when(productFacade.reactivate(any())).thenReturn(Result.failure(
            from(notificationWith(CatalogErrorCodes.PRODUCT_NOT_FOUND, "Produto não encontrado.", null))));

        mockMvc.perform(post("/api/v1/products/{id}/reactivate", UUID.randomUUID()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.errors[0].code").value(CatalogErrorCodes.PRODUCT_NOT_FOUND.code()));
    }
}

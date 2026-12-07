package com.pizzify.product.domain.enums;

import com.pizzify.shared.domain.ErrorCode;

/**
 * Códigos de erro do contexto Catálogo (produtos + categorias). Um único catálogo por contexto,
 * espelhando {@code CustomerErrorCodes}. O {@code code} é estável; a mensagem é texto que pode mudar.
 */
public enum CatalogErrorCodes implements ErrorCode {

    // Categoria
    CATEGORY_NOT_FOUND("category.not_found"),
    CATEGORY_NAME_REQUIRED("category.name.required"),
    CATEGORY_NAME_LENGTH("category.name.length"),
    CATEGORY_NAME_DUPLICATED("category.name.duplicated"),
    CATEGORY_ALREADY_INACTIVE("category.already_inactive"),
    CATEGORY_ALREADY_ACTIVE("category.already_active"),
    CATEGORY_HAS_PRODUCTS("category.has_products"),

    // Produto
    PRODUCT_NOT_FOUND("product.not_found"),
    PRODUCT_NAME_REQUIRED("product.name.required"),
    PRODUCT_NAME_LENGTH("product.name.length"),
    PRODUCT_DESCRIPTION_LENGTH("product.description.length"),
    PRODUCT_CATEGORY_REQUIRED("product.category.required"),
    PRODUCT_CATEGORY_INVALID("product.category.invalid"),
    PRODUCT_PRICE_REQUIRED("product.price.required"),
    PRODUCT_PRICE_INVALID("product.price.invalid"),
    PRODUCT_NAME_DUPLICATED("product.name.duplicated"),
    PRODUCT_ALREADY_UNAVAILABLE("product.already_unavailable"),
    PRODUCT_ALREADY_AVAILABLE("product.already_available"),

    // Validação de topo (múltiplos erros acumulados)
    VALIDATION_FAILED("catalog.validation_failed");

    private final String code;

    CatalogErrorCodes(final String code) {
        this.code = code;
    }

    @Override
    public String code() {
        return code;
    }
}

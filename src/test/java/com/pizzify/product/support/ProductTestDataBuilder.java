package com.pizzify.product.support;

import com.pizzify.product.application.common.ProductResponse;
import com.pizzify.product.domain.aggregate.CategoryId;
import com.pizzify.product.domain.aggregate.Product;
import com.pizzify.product.domain.aggregate.ProductId;
import com.pizzify.product.domain.enums.ProductAvailability;
import com.pizzify.product.domain.valueobject.Price;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Test Data Builder do agregado {@link Product}: monta um produto já existente (reconstituído)
 * com valores padrão válidos, sobrescritos de forma fluente só onde o teste se importa.
 */
public final class ProductTestDataBuilder {

    private ProductId id = ProductId.newId();
    private String name = "Marguerita";
    private String description = "Pizza clássica de muçarela e manjericão";
    private CategoryId categoryId = CategoryId.newId();
    private Price price = Price.ofTrusted(new BigDecimal("39.90"));
    private ProductAvailability availability = ProductAvailability.AVAILABLE;
    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();

    private ProductTestDataBuilder() {
    }

    public static ProductTestDataBuilder aProduct() {
        return new ProductTestDataBuilder();
    }

    public ProductTestDataBuilder withId(final ProductId id) {
        this.id = id;
        return this;
    }

    public ProductTestDataBuilder withName(final String name) {
        this.name = name;
        return this;
    }

    public ProductTestDataBuilder withDescription(final String description) {
        this.description = description;
        return this;
    }

    public ProductTestDataBuilder withCategoryId(final CategoryId categoryId) {
        this.categoryId = categoryId;
        return this;
    }

    public ProductTestDataBuilder withPrice(final BigDecimal amount) {
        this.price = Price.ofTrusted(amount);
        return this;
    }

    public ProductTestDataBuilder withAvailability(final ProductAvailability availability) {
        this.availability = availability;
        return this;
    }

    public ProductTestDataBuilder available() {
        return withAvailability(ProductAvailability.AVAILABLE);
    }

    public ProductTestDataBuilder unavailable() {
        return withAvailability(ProductAvailability.UNAVAILABLE);
    }

    public Product build() {
        return Product.builder()
            .id(id)
            .name(name)
            .description(description)
            .categoryId(categoryId)
            .price(price)
            .availability(availability)
            .createdAt(createdAt)
            .updatedAt(updatedAt)
            .build();
    }

    public ProductResponse buildResponse() {
        return ProductResponse.from(build());
    }
}

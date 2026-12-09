package com.pizzify.product.support;

import com.pizzify.product.domain.aggregate.Category;
import com.pizzify.product.domain.aggregate.CategoryId;
import com.pizzify.product.application.common.CategoryResponse;
import com.pizzify.product.domain.enums.CategoryStatus;

import java.time.Instant;

/**
 * Test Data Builder do agregado {@link Category}: monta uma categoria já existente (reconstituída)
 * com valores padrão válidos, sobrescritos de forma fluente só onde o teste se importa.
 * Mantém os testes focados no comportamento, não na montagem do dado.
 */
public final class CategoryTestDataBuilder {

    private CategoryId id = CategoryId.newId();
    private String name = "Pizzas";
    private CategoryStatus status = CategoryStatus.ACTIVE;
    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();

    private CategoryTestDataBuilder() {
    }

    public static CategoryTestDataBuilder aCategory() {
        return new CategoryTestDataBuilder();
    }

    public CategoryTestDataBuilder withId(final CategoryId id) {
        this.id = id;
        return this;
    }

    public CategoryTestDataBuilder withName(final String name) {
        this.name = name;
        return this;
    }

    public CategoryTestDataBuilder withStatus(final CategoryStatus status) {
        this.status = status;
        return this;
    }

    public CategoryTestDataBuilder active() {
        return withStatus(CategoryStatus.ACTIVE);
    }

    public CategoryTestDataBuilder inactive() {
        return withStatus(CategoryStatus.INACTIVE);
    }

    public CategoryTestDataBuilder createdAt(final Instant createdAt) {
        this.createdAt = createdAt;
        return this;
    }

    public CategoryTestDataBuilder updatedAt(final Instant updatedAt) {
        this.updatedAt = updatedAt;
        return this;
    }

    /**
     * Reconstitui um agregado existente, como viria do repositório.
     */
    public Category build() {
        return Category.builder()
            .id(id)
            .name(name)
            .status(status)
            .createdAt(createdAt)
            .updatedAt(updatedAt)
            .build();
    }

    /**
     * Projeção de apresentação correspondente ao agregado montado.
     */
    public CategoryResponse buildResponse() {
        return CategoryResponse.from(build());
    }
}

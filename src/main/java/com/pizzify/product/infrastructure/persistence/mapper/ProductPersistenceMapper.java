package com.pizzify.product.infrastructure.persistence.mapper;

import com.pizzify.product.domain.aggregate.CategoryId;
import com.pizzify.product.domain.aggregate.Product;
import com.pizzify.product.domain.aggregate.ProductId;
import com.pizzify.product.domain.valueobject.Price;
import com.pizzify.product.infrastructure.persistence.entity.ProductJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class ProductPersistenceMapper {

    public Product from(final ProductJpaEntity entity) {
        return Product.builder()
            .id(ProductId.of(entity.getId()))
            .name(entity.getName())
            .description(entity.getDescription())
            .categoryId(CategoryId.of(entity.getCategoryId()))
            .price(Price.ofTrusted(entity.getPrice()))
            .availability(entity.getAvailability())
            .createdAt(entity.getCreatedAt())
            .updatedAt(entity.getUpdatedAt())
            .build();
    }

    public void apply(final Product product, final ProductJpaEntity entity) {
        entity.setId(product.getId().getValue());
        entity.setName(product.getName());
        entity.setDescription(product.getDescription());
        entity.setCategoryId(product.getCategoryId().getValue());
        entity.setPrice(product.getPrice().amount());
        entity.setAvailability(product.getAvailability());
        entity.setCreatedAt(product.getCreatedAt());
        entity.setUpdatedAt(product.getUpdatedAt());
    }
}

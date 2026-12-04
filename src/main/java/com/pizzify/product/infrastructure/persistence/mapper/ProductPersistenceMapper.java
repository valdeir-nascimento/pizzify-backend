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
        return Product.reconstitute(
            ProductId.of(entity.getId()),
            entity.getName(),
            entity.getDescription(),
            CategoryId.of(entity.getCategoryId()),
            Price.ofTrusted(entity.getPrice()),
            entity.getAvailability(),
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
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

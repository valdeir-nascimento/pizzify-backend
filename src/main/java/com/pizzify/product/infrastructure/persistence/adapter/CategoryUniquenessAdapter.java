package com.pizzify.product.infrastructure.persistence.adapter;

import com.pizzify.product.domain.aggregate.CategoryId;
import com.pizzify.product.domain.gateway.CategoryUniquenessGateway;
import com.pizzify.product.infrastructure.persistence.repository.CategoryJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class CategoryUniquenessAdapter implements CategoryUniquenessGateway {

    private final CategoryJpaRepository categoryJpaRepository;

    @Override
    public boolean existsByName(String name) {
        return categoryJpaRepository.existsByNameIgnoreCase(name);
    }

    @Override
    public boolean existsOtherByName(String name, CategoryId excludeId) {
        return categoryJpaRepository.existsOtherByNameIgnoreCase(name, excludeId.getValue());
    }
}

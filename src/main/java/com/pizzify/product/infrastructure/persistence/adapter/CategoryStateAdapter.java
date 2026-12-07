package com.pizzify.product.infrastructure.persistence.adapter;

import com.pizzify.product.domain.aggregate.CategoryId;
import com.pizzify.product.domain.enums.CategoryStatus;
import com.pizzify.product.domain.gateway.CategoryStateGateway;
import com.pizzify.product.infrastructure.persistence.repository.CategoryJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CategoryStateAdapter implements CategoryStateGateway {

    private final CategoryJpaRepository categoryJpaRepository;

    @Override
    public Optional<CategoryStatus> findStatusById(CategoryId id) {
        return categoryJpaRepository.findStatusById(id.getValue());
    }
}

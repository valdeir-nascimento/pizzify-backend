package com.pizzify.product.infrastructure.persistence.adapter;

import com.pizzify.product.domain.aggregate.Category;
import com.pizzify.product.domain.enums.CategoryStatus;
import com.pizzify.product.domain.gateway.CategoryQueryGateway;
import com.pizzify.product.infrastructure.persistence.mapper.CategoryPersistenceMapper;
import com.pizzify.product.infrastructure.persistence.repository.CategoryJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class CategoryQueryAdapter implements CategoryQueryGateway {

    private final CategoryJpaRepository categoryJpaRepository;
    private final CategoryPersistenceMapper mapper;

    @Override
    public List<Category> findAll(CategoryStatus status, int page, int size) {
        final PageRequest pageable = PageRequest.of(page, size, Sort.by("name"));
        final var result = (status == null)
            ? categoryJpaRepository.findAll(pageable)
            : categoryJpaRepository.findByStatus(status, pageable);
        return result.map(mapper::from).getContent();
    }

    @Override
    public long count(CategoryStatus status) {
        return (status == null) ? categoryJpaRepository.count() : categoryJpaRepository.countByStatus(status);
    }
}

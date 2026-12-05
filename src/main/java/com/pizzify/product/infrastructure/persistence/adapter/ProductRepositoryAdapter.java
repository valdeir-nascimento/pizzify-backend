package com.pizzify.product.infrastructure.persistence.adapter;

import com.pizzify.product.domain.aggregate.CategoryId;
import com.pizzify.product.domain.aggregate.Product;
import com.pizzify.product.domain.aggregate.ProductId;
import com.pizzify.product.domain.enums.ProductAvailability;
import com.pizzify.product.domain.gateway.ProductPersistenceGateway;
import com.pizzify.product.domain.gateway.ProductQueryGateway;
import com.pizzify.product.domain.gateway.ProductUniquenessGateway;
import com.pizzify.product.infrastructure.persistence.entity.ProductJpaEntity;
import com.pizzify.product.infrastructure.persistence.mapper.ProductPersistenceMapper;
import com.pizzify.product.infrastructure.persistence.repository.ProductJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class ProductRepositoryAdapter
    implements ProductPersistenceGateway, ProductUniquenessGateway, ProductQueryGateway {

    private final ProductJpaRepository productJpaRepository;
    private final ProductPersistenceMapper mapper;

    @Override
    public Product save(Product product) {
        // Carrega a entidade gerenciada quando já existe (preservando a @Version para o lock otimista)
        // e cria uma nova quando não existe — o JPA decide insert/update sozinho, sem flag no domínio.
        final ProductJpaEntity entity = productJpaRepository.findById(product.getId().getValue())
            .orElseGet(ProductJpaEntity::new);
        mapper.apply(product, entity);
        productJpaRepository.save(entity);
        return product;
    }

    @Override
    public Optional<Product> findById(ProductId id) {
        return productJpaRepository.findById(id.getValue()).map(mapper::from);
    }

    @Override
    public boolean existsByNameAndCategory(String name, CategoryId categoryId) {
        return productJpaRepository.existsByNameAndCategory(name, categoryId.getValue());
    }

    @Override
    public boolean existsOtherByNameAndCategory(String name, CategoryId categoryId, ProductId excludeId) {
        return productJpaRepository.existsOtherByNameAndCategory(name, categoryId.getValue(), excludeId.getValue());
    }

    @Override
    public List<Product> findAll(CategoryId categoryId, ProductAvailability availability, int page, int size) {
        final PageRequest pageable = PageRequest.of(page, size, Sort.by("name"));
        final UUID category = categoryId == null ? null : categoryId.getValue();
        final Page<ProductJpaEntity> result;
        if (category != null && availability != null) {
            result = productJpaRepository.findByCategoryIdAndAvailability(category, availability, pageable);
        } else if (category != null) {
            result = productJpaRepository.findByCategoryId(category, pageable);
        } else if (availability != null) {
            result = productJpaRepository.findByAvailability(availability, pageable);
        } else {
            result = productJpaRepository.findAll(pageable);
        }
        return result.map(mapper::from).getContent();
    }

    @Override
    public long count(CategoryId categoryId, ProductAvailability availability) {
        final UUID category = categoryId == null ? null : categoryId.getValue();
        if (category != null && availability != null) {
            return productJpaRepository.countByCategoryAndAvailability(category, availability);
        } else if (category != null) {
            return productJpaRepository.countByCategoryId(category);
        } else if (availability != null) {
            return productJpaRepository.countByAvailability(availability);
        }
        return productJpaRepository.count();
    }
}

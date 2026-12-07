package com.pizzify.customer.infrastructure.persistence.repository;

import com.pizzify.customer.domain.enums.CustomerStatus;
import com.pizzify.customer.infrastructure.persistence.entity.CustomerJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface CustomerJpaRepository extends JpaRepository<CustomerJpaEntity, UUID> {

    @Override
    @EntityGraph(attributePaths = "addresses")
    Optional<CustomerJpaEntity> findById(UUID id);

    /**
     * Existe algum cliente com este e-mail e status? (o e-mail é armazenado já normalizado em
     * minúsculas, então a comparação por igualdade basta).
     */
    @Query("""
        SELECT COUNT(c) > 0
        FROM CustomerJpaEntity c
        WHERE c.email = :email
          AND c.status = :status
        """)
    boolean existsCustomerWithEmailAndStatus(@Param("email") String email, @Param("status") CustomerStatus status);

    /**
     * Existe OUTRO cliente (id diferente de {@code excludeId}) com este e-mail e status?
     * Usado na atualização, para não acusar o próprio cliente ao revalidar a unicidade.
     */
    @Query("""
        SELECT COUNT(c) > 0
        FROM CustomerJpaEntity c
        WHERE c.email = :email
          AND c.status = :status
          AND c.id <> :excludeId
        """)
    boolean existsOtherCustomerWithEmailAndStatus(@Param("email") String email, @Param("status") CustomerStatus status, @Param("excludeId") UUID excludeId);

    Page<CustomerJpaEntity> findByStatus(CustomerStatus status, Pageable pageable);

    long countByStatus(CustomerStatus status);
}

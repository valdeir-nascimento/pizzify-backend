package com.pizzify.identity.infrastructure.persistence.repository;

import com.pizzify.identity.domain.enums.AccountStatus;
import com.pizzify.identity.domain.enums.Role;
import com.pizzify.identity.infrastructure.persistence.entity.AccountJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface AccountJpaRepository extends JpaRepository<AccountJpaEntity, UUID> {

    Optional<AccountJpaEntity> findByLoginIdentifier(String loginIdentifier);

    boolean existsByLoginIdentifier(String loginIdentifier);

    @Query("SELECT COUNT(a) > 0 FROM AccountJpaEntity a JOIN a.roles r WHERE r = :role")
    boolean existsByRole(@Param("role") Role role);

    @Query("""
        SELECT DISTINCT a
        FROM AccountJpaEntity a
        WHERE (:status IS NULL OR a.status = :status)
          AND (:role IS NULL OR :role MEMBER OF a.roles)
        """)
    Page<AccountJpaEntity> search(
        @Param("role") Role role,
        @Param("status") AccountStatus status,
        Pageable pageable);

    @Query("""
        SELECT COUNT(DISTINCT a)
        FROM AccountJpaEntity a
        WHERE (:status IS NULL OR a.status = :status)
          AND (:role IS NULL OR :role MEMBER OF a.roles)
        """)
    long countSearch(@Param("role") Role role, @Param("status") AccountStatus status);
}

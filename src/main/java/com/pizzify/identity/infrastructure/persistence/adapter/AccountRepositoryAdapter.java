package com.pizzify.identity.infrastructure.persistence.adapter;

import com.pizzify.identity.domain.aggregate.Account;
import com.pizzify.identity.domain.aggregate.AccountId;
import com.pizzify.identity.domain.enums.AccountStatus;
import com.pizzify.identity.domain.enums.Role;
import com.pizzify.identity.domain.gateway.AccountPersistenceGateway;
import com.pizzify.identity.domain.gateway.AccountQueryGateway;
import com.pizzify.identity.domain.valueobject.LoginIdentifier;
import com.pizzify.identity.infrastructure.persistence.entity.AccountJpaEntity;
import com.pizzify.identity.infrastructure.persistence.mapper.AccountPersistenceMapper;
import com.pizzify.identity.infrastructure.persistence.repository.AccountJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Adapter de persistência do agregado {@link Account}: implementa a escrita/localização
 * ({@link AccountPersistenceGateway}) e a leitura paginada ({@link AccountQueryGateway}). O {@code save}
 * faz load-then-apply-or-create, deixando o JPA decidir insert/update, sem flag {@code isNew} no domínio.
 */
@Repository
@RequiredArgsConstructor
public class AccountRepositoryAdapter implements AccountPersistenceGateway, AccountQueryGateway {

    private final AccountJpaRepository repository;
    private final AccountPersistenceMapper mapper;

    @Override
    public Account save(final Account account) {
        final AccountJpaEntity entity = repository.findById(account.getId().getValue())
            .map(managed -> {
                mapper.apply(account, managed);
                return managed;
            })
            .orElseGet(() -> mapper.from(account));
        repository.save(entity);
        return account;
    }

    @Override
    public Optional<Account> findById(final AccountId id) {
        return repository.findById(id.getValue()).map(mapper::toDomain);
    }

    @Override
    public Optional<Account> findByLoginIdentifier(final LoginIdentifier loginIdentifier) {
        return repository.findByLoginIdentifier(loginIdentifier.value()).map(mapper::toDomain);
    }

    @Override
    public boolean existsByLoginIdentifier(final LoginIdentifier loginIdentifier) {
        return repository.existsByLoginIdentifier(loginIdentifier.value());
    }

    @Override
    public boolean existsByRole(final Role role) {
        return repository.existsByRole(role);
    }

    @Override
    public List<Account> findAll(final Role role, final AccountStatus status, final int page, final int size) {
        final PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return repository.search(role, status, pageable).map(mapper::toDomain).getContent();
    }

    @Override
    public long count(final Role role, final AccountStatus status) {
        return repository.countSearch(role, status);
    }
}

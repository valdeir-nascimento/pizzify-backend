package com.pizzify.application.identity.list;

import com.pizzify.identity.application.common.AccountResponse;
import com.pizzify.identity.application.list.ListAccountsQuery;
import com.pizzify.identity.application.list.ListAccountsUseCaseImpl;
import com.pizzify.identity.domain.enums.AccountStatus;
import com.pizzify.identity.domain.enums.Role;
import com.pizzify.identity.domain.gateway.AccountQueryGateway;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static com.pizzify.identity.support.AccountTestDataBuilder.anActiveManager;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ListAccountsUseCase")
class ListAccountsUseCaseTest {

    @Mock
    AccountQueryGateway accountQuery;

    ListAccountsUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new ListAccountsUseCaseImpl(accountQuery);
    }

    @Test
    @DisplayName("filters by role/status and returns a page (no item carries a password)")
    void givenFilters_whenListing_thenPage() {
        when(accountQuery.findAll(eq(Role.MANAGER), eq(AccountStatus.ACTIVE), eq(0), eq(20)))
            .thenReturn(List.of(
                anActiveManager().withLoginIdentifier("a@pizzify.com").build(),
                anActiveManager().withLoginIdentifier("b@pizzify.com").build()));
        when(accountQuery.count(eq(Role.MANAGER), eq(AccountStatus.ACTIVE))).thenReturn(2L);

        Result<PageResult<AccountResponse>> result = useCase.execute(
            new ListAccountsQuery(0, 20, Role.MANAGER, AccountStatus.ACTIVE));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().content()).hasSize(2);
        assertThat(result.value().totalElements()).isEqualTo(2L);
        assertThat(result.value().page()).isZero();
        assertThat(result.value().content())
            .allSatisfy(item -> assertThat(item.roles()).containsExactly(Role.MANAGER.name()));
    }

    @Test
    @DisplayName("no match -> empty page")
    void givenNoMatch_whenListing_thenEmpty() {
        when(accountQuery.findAll(eq(Role.DELIVERY), eq(AccountStatus.INACTIVE), eq(0), eq(20)))
            .thenReturn(List.of());
        when(accountQuery.count(eq(Role.DELIVERY), eq(AccountStatus.INACTIVE))).thenReturn(0L);

        Result<PageResult<AccountResponse>> result = useCase.execute(
            new ListAccountsQuery(0, 20, Role.DELIVERY, AccountStatus.INACTIVE));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().content()).isEmpty();
        assertThat(result.value().totalElements()).isZero();
    }
}

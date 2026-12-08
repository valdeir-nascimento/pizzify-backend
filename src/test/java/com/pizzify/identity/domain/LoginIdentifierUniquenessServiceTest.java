package com.pizzify.identity.domain;

import com.pizzify.identity.domain.enums.IdentityErrorCodes;
import com.pizzify.identity.domain.gateway.AccountPersistenceGateway;
import com.pizzify.identity.domain.service.LoginIdentifierUniquenessService;
import com.pizzify.identity.domain.valueobject.LoginIdentifier;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("LoginIdentifierUniquenessService domain service")
class LoginIdentifierUniquenessServiceTest {

    @Mock
    AccountPersistenceGateway persistence;

    @Test
    @DisplayName("duplicate login -> identity.loginIdentifier.duplicate")
    void givenExisting_whenRequireUnique_thenDuplicate() {
        when(persistence.existsByLoginIdentifier(any())).thenReturn(true);
        LoginIdentifierUniquenessService service = new LoginIdentifierUniquenessService(persistence);

        assertThatThrownBy(() -> service.requireUnique(LoginIdentifier.of("dup@pizzify.com")))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(IdentityErrorCodes.LOGIN_IDENTIFIER_DUPLICATE));
    }

    @Test
    @DisplayName("free login -> no refusal")
    void givenFree_whenRequireUnique_thenOk() {
        when(persistence.existsByLoginIdentifier(any())).thenReturn(false);
        LoginIdentifierUniquenessService service = new LoginIdentifierUniquenessService(persistence);

        assertThatCode(() -> service.requireUnique(LoginIdentifier.of("free@pizzify.com")))
            .doesNotThrowAnyException();
    }
}

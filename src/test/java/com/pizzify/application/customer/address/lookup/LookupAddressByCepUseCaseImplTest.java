package com.pizzify.application.customer.address.lookup;

import com.pizzify.customer.application.address.lookup.CepLookupResponse;
import com.pizzify.customer.application.address.lookup.LookupAddressByCepQuery;
import com.pizzify.customer.application.address.lookup.LookupAddressByCepUseCaseImpl;
import com.pizzify.customer.domain.enums.CustomerErrorCodes;
import com.pizzify.customer.domain.gateway.AddressLookupGateway;
import com.pizzify.customer.domain.valueobject.Cep;
import com.pizzify.customer.domain.valueobject.CepAddress;
import com.pizzify.customer.domain.valueobject.CepLookupResult;
import com.pizzify.shared.application.ErrorType;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("LookupAddressByCepUseCase")
class LookupAddressByCepUseCaseImplTest {

    @Mock
    AddressLookupGateway addressLookup;

    @Test
    @DisplayName("Returns the address data when the CEP is found")
    void givenFoundCep_whenLookingUp_thenReturnSuccessWithAddress() {
        // given
        LookupAddressByCepUseCaseImpl useCase = new LookupAddressByCepUseCaseImpl(addressLookup);
        CepAddress address = CepAddress.of("01001000", "Praça da Sé", "Sé", "São Paulo", "SP");
        when(addressLookup.lookup(any(Cep.class))).thenReturn(new CepLookupResult.Found(address));

        // when
        Result<CepLookupResponse> result = useCase.execute(new LookupAddressByCepQuery("01001-000"));

        // then
        assertThat(result.isSuccess()).isTrue();
        CepLookupResponse body = result.value();
        assertThat(body.cep()).isEqualTo("01001000");
        assertThat(body.street()).isEqualTo("Praça da Sé");
        assertThat(body.district()).isEqualTo("Sé");
        assertThat(body.city()).isEqualTo("São Paulo");
        assertThat(body.state()).isEqualTo("SP");
    }

    @Test
    @DisplayName("Returns cep.not_found when the CEP does not exist")
    void givenNotFoundCep_whenLookingUp_thenReturnNotFoundFailure() {
        // given
        LookupAddressByCepUseCaseImpl useCase = new LookupAddressByCepUseCaseImpl(addressLookup);
        when(addressLookup.lookup(any(Cep.class))).thenReturn(new CepLookupResult.NotFound());

        // when
        Result<CepLookupResponse> result = useCase.execute(new LookupAddressByCepQuery("99999999"));

        // then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        assertThat(result.error().code()).isEqualTo(CustomerErrorCodes.CEP_NOT_FOUND.code());
    }

    @Test
    @DisplayName("Returns cep.lookup_unavailable (503) when the source is unavailable")
    void givenUnavailableSource_whenLookingUp_thenReturnDependencyUnavailableFailure() {
        // given
        LookupAddressByCepUseCaseImpl useCase = new LookupAddressByCepUseCaseImpl(addressLookup);
        when(addressLookup.lookup(any(Cep.class))).thenReturn(new CepLookupResult.Unavailable());

        // when
        Result<CepLookupResponse> result = useCase.execute(new LookupAddressByCepQuery("01001000"));

        // then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.DEPENDENCY_UNAVAILABLE);
        assertThat(result.error().code()).isEqualTo(CustomerErrorCodes.CEP_LOOKUP_UNAVAILABLE.code());
    }

    @Test
    @DisplayName("Rejects an invalid CEP format without calling the external source")
    void givenInvalidCepFormat_whenLookingUp_thenReturnValidationFailureAndSkipSource() {
        // given
        LookupAddressByCepUseCaseImpl useCase = new LookupAddressByCepUseCaseImpl(addressLookup);

        // when
        Result<CepLookupResponse> result = useCase.execute(new LookupAddressByCepQuery("123"));

        // then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().details()).containsKey("zipCode");
        verifyNoInteractions(addressLookup);
    }
}

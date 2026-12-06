package com.pizzify.application.customer.list;

import com.pizzify.customer.application.common.CustomerResponse;
import com.pizzify.customer.application.retrieve.list.ListCustomersQuery;
import com.pizzify.customer.application.retrieve.list.ListCustomersUseCaseImpl;
import com.pizzify.customer.domain.aggregate.Customer;
import com.pizzify.customer.domain.gateway.CustomerQueryGateway;
import com.pizzify.customer.domain.valueobject.DeliveryAddressData;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ListCustomersUseCase")
class ListCustomersUseCaseTest {

    @Mock
    CustomerQueryGateway query;

    private Customer sample(String email) {
        DeliveryAddressData address = new DeliveryAddressData("Rua", "1", null, "Centro", "São Paulo", "SP", "01001-000");
        return Customer.create("Cliente", email, "+55 11 98888-7777", List.of(address));
    }

    @Test
    @DisplayName("Returns a paged result of active customers")
    void givenActiveCustomers_whenListing_thenReturnPagedResult() {
        // given
        ListCustomersUseCaseImpl useCase = new ListCustomersUseCaseImpl(query);
        when(query.findActive(0, 20)).thenReturn(List.of(sample("a@x.com"), sample("b@x.com")));
        when(query.countActive()).thenReturn(2L);

        // when
        Result<PageResult<CustomerResponse>> result = useCase.execute(new ListCustomersQuery(0, 20));

        // then
        assertThat(result.isSuccess()).isTrue();
        PageResult<CustomerResponse> page = result.value();
        assertThat(page.content()).hasSize(2);
        assertThat(page.totalElements()).isEqualTo(2L);
        assertThat(page.totalPages()).isEqualTo(1);
    }

    @Test
    @DisplayName("Returns an empty page without error when there are no customers")
    void givenNoCustomers_whenListing_thenReturnEmptyPage() {
        // given
        ListCustomersUseCaseImpl useCase = new ListCustomersUseCaseImpl(query);
        when(query.findActive(0, 20)).thenReturn(List.of());
        when(query.countActive()).thenReturn(0L);

        // when
        Result<PageResult<CustomerResponse>> result = useCase.execute(new ListCustomersQuery(0, 20));

        // then
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().content()).isEmpty();
    }
}

package com.pizzify.order.domain;

import com.pizzify.order.domain.gateway.view.AddressView;
import com.pizzify.order.domain.valueobject.DeliveryAddressSnapshot;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("DeliveryAddressSnapshot value object")
class DeliveryAddressSnapshotTest {

    @Test
    @DisplayName("Builds a snapshot copying every field from the address view")
    void givenAddressView_whenBuilding_thenCopiesFields() {
        AddressView view = new AddressView(
            UUID.randomUUID(), "Rua das Pizzas", "100", "Apto 12", "Centro", "Sao Paulo", "SP", "01001-000");

        DeliveryAddressSnapshot snapshot = DeliveryAddressSnapshot.of(view);

        assertThat(snapshot.street()).isEqualTo("Rua das Pizzas");
        assertThat(snapshot.number()).isEqualTo("100");
        assertThat(snapshot.complement()).isEqualTo("Apto 12");
        assertThat(snapshot.district()).isEqualTo("Centro");
        assertThat(snapshot.city()).isEqualTo("Sao Paulo");
        assertThat(snapshot.state()).isEqualTo("SP");
        assertThat(snapshot.zipCode()).isEqualTo("01001-000");
    }

    @Test
    @DisplayName("Keeps an optional complement as null")
    void givenNoComplement_whenBuilding_thenComplementIsNull() {
        AddressView view = new AddressView(
            UUID.randomUUID(), "Rua das Pizzas", "100", null, "Centro", "Sao Paulo", "SP", "01001-000");

        DeliveryAddressSnapshot snapshot = DeliveryAddressSnapshot.of(view);

        assertThat(snapshot.complement()).isNull();
        assertThat(snapshot.street()).isEqualTo("Rua das Pizzas");
    }
}

package com.pizzify.inventory.domain;

import com.pizzify.inventory.domain.enums.InventoryErrorCodes;
import com.pizzify.inventory.domain.gateway.StockItemPersistenceGateway;
import com.pizzify.inventory.domain.service.StockItemUniquenessService;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("StockItemUniquenessService")
class StockItemUniquenessServiceTest {

    @Mock
    StockItemPersistenceGateway persistence;

    @Test
    @DisplayName("Rejects a name already taken")
    void givenExistingName_whenRequiring_thenThrowDuplicate() {
        when(persistence.existsByName("Farinha")).thenReturn(true);
        StockItemUniquenessService service = new StockItemUniquenessService(persistence);

        assertThatThrownBy(() -> service.requireNameAvailable("Farinha"))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(InventoryErrorCodes.INVENTORY_ITEM_NAME_DUPLICATE));
    }

    @Test
    @DisplayName("Accepts an available name")
    void givenFreeName_whenRequiring_thenNoError() {
        when(persistence.existsByName("Fermento")).thenReturn(false);
        StockItemUniquenessService service = new StockItemUniquenessService(persistence);

        assertThatCode(() -> service.requireNameAvailable("Fermento")).doesNotThrowAnyException();
    }
}

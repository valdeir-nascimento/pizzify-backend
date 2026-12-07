package com.pizzify.application.inventory.stockitem.retrieve.get;

import com.pizzify.inventory.application.common.StockItemResponse;
import com.pizzify.inventory.application.stockitem.retrieve.get.GetStockItemByIdQuery;
import com.pizzify.inventory.application.stockitem.retrieve.get.GetStockItemByIdUseCaseImpl;
import com.pizzify.inventory.domain.aggregate.StockItem;
import com.pizzify.inventory.domain.aggregate.StockItemId;
import com.pizzify.inventory.domain.enums.InventoryErrorCodes;
import com.pizzify.inventory.domain.gateway.StockItemPersistenceGateway;
import com.pizzify.shared.application.ErrorType;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static com.pizzify.inventory.support.StockItemTestDataBuilder.aStockItem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GetStockItemByIdUseCase")
class GetStockItemByIdUseCaseTest {

    @Mock
    StockItemPersistenceGateway persistence;

    @InjectMocks
    GetStockItemByIdUseCaseImpl useCase;

    @Test
    @DisplayName("Returns the item when it exists")
    void givenExistingItem_whenGettingById_thenSuccess() {
        StockItemId id = StockItemId.newId();
        StockItem item = aStockItem().withId(id).withName("Farinha").build();
        when(persistence.findById(id)).thenReturn(Optional.of(item));

        Result<StockItemResponse> result = useCase.execute(new GetStockItemByIdQuery(id.getValue()));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().name()).isEqualTo("Farinha");
    }

    @Test
    @DisplayName("Rejects an inexistent item with NOT_FOUND")
    void givenMissingItem_whenGettingById_thenReturnNotFound() {
        when(persistence.findById(any())).thenReturn(Optional.empty());

        Result<StockItemResponse> result = useCase.execute(new GetStockItemByIdQuery(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        assertThat(result.error().code()).isEqualTo(InventoryErrorCodes.INVENTORY_ITEM_NOT_FOUND.code());
    }
}

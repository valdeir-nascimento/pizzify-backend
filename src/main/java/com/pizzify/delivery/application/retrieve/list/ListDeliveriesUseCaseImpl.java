package com.pizzify.delivery.application.retrieve.list;

import com.pizzify.delivery.application.common.DeliveryResponse;
import com.pizzify.delivery.domain.aggregate.Delivery;
import com.pizzify.delivery.domain.gateway.DeliveryQueryGateway;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListDeliveriesUseCaseImpl implements ListDeliveriesUseCase {

    private final DeliveryQueryGateway deliveryQuery;

    @Override
    @Transactional(readOnly = true)
    public Result<PageResult<DeliveryResponse>> execute(final ListDeliveriesQuery query) {
        final int page = Math.max(query.page(), 0);
        final int size = query.size() <= 0 ? 20 : Math.min(query.size(), 100);

        final List<Delivery> deliveries = deliveryQuery.findAll(query.status(), query.courierId(), page, size);
        final long total = deliveryQuery.count(query.status(), query.courierId());

        final List<DeliveryResponse> content = deliveries.stream().map(DeliveryResponse::from).toList();

        return Result.success(PageResult.of(content, page, size, total));
    }
}

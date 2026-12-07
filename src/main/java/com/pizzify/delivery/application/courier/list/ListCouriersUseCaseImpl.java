package com.pizzify.delivery.application.courier.list;

import com.pizzify.delivery.application.common.CourierResponse;
import com.pizzify.delivery.domain.aggregate.Courier;
import com.pizzify.delivery.domain.gateway.CourierQueryGateway;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListCouriersUseCaseImpl implements ListCouriersUseCase {

    private final CourierQueryGateway courierQuery;

    @Override
    @Transactional(readOnly = true)
    public Result<PageResult<CourierResponse>> execute(final ListCouriersQuery query) {
        final int page = Math.max(query.page(), 0);
        final int size = query.size() <= 0 ? 20 : Math.min(query.size(), 100);

        final List<Courier> couriers = courierQuery.findAll(page, size);
        final long total = courierQuery.count();

        final List<CourierResponse> content = couriers.stream().map(CourierResponse::from).toList();

        return Result.success(PageResult.of(content, page, size, total));
    }
}

package com.pizzify.kitchen.application.retrieve.queue;

import com.pizzify.kitchen.application.common.KitchenTicketResponse;
import com.pizzify.kitchen.domain.aggregate.KitchenTicket;
import com.pizzify.kitchen.domain.gateway.KitchenTicketQueryGateway;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListProductionQueueUseCaseImpl implements ListProductionQueueUseCase {

    private final KitchenTicketQueryGateway kitchenQuery;

    @Override
    @Transactional(readOnly = true)
    public Result<PageResult<KitchenTicketResponse>> execute(final ListProductionQueueQuery query) {
        final int page = Math.max(query.page(), 0);
        final int size = query.size() <= 0 ? 20 : Math.min(query.size(), 100);

        final List<KitchenTicket> tickets = kitchenQuery.findQueue(query.status(), page, size);
        final long total = kitchenQuery.count(query.status());

        final List<KitchenTicketResponse> content = tickets.stream().map(KitchenTicketResponse::from).toList();

        return Result.success(PageResult.of(content, page, size, total));
    }
}

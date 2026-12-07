package com.pizzify.delivery.application.facade;

import com.pizzify.delivery.application.common.DeliveryResponse;
import com.pizzify.delivery.application.confirm.ConfirmDeliveryCommand;
import com.pizzify.delivery.application.confirm.ConfirmDeliveryUseCase;
import com.pizzify.delivery.application.dispatch.DispatchDeliveryCommand;
import com.pizzify.delivery.application.dispatch.DispatchDeliveryUseCase;
import com.pizzify.delivery.application.fail.FailDeliveryCommand;
import com.pizzify.delivery.application.fail.FailDeliveryUseCase;
import com.pizzify.delivery.application.register.RegisterDeliveryCommand;
import com.pizzify.delivery.application.register.RegisterDeliveryUseCase;
import com.pizzify.delivery.application.retrieve.get.GetDeliveryByIdQuery;
import com.pizzify.delivery.application.retrieve.get.GetDeliveryByIdUseCase;
import com.pizzify.delivery.application.retrieve.getbyorder.GetDeliveryByOrderQuery;
import com.pizzify.delivery.application.retrieve.getbyorder.GetDeliveryByOrderUseCase;
import com.pizzify.delivery.application.retrieve.list.ListDeliveriesQuery;
import com.pizzify.delivery.application.retrieve.list.ListDeliveriesUseCase;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DeliveryFacadeApplicationService implements DeliveryFacade {

    private final RegisterDeliveryUseCase registerDeliveryUseCase;
    private final DispatchDeliveryUseCase dispatchDeliveryUseCase;
    private final ConfirmDeliveryUseCase confirmDeliveryUseCase;
    private final FailDeliveryUseCase failDeliveryUseCase;
    private final GetDeliveryByIdUseCase getDeliveryByIdUseCase;
    private final GetDeliveryByOrderUseCase getDeliveryByOrderUseCase;
    private final ListDeliveriesUseCase listDeliveriesUseCase;

    @Override
    public Result<DeliveryResponse> register(final RegisterDeliveryCommand command) {
        return registerDeliveryUseCase.execute(command);
    }

    @Override
    public Result<DeliveryResponse> dispatch(final DispatchDeliveryCommand command) {
        return dispatchDeliveryUseCase.execute(command);
    }

    @Override
    public Result<DeliveryResponse> confirmDelivery(final ConfirmDeliveryCommand command) {
        return confirmDeliveryUseCase.execute(command);
    }

    @Override
    public Result<DeliveryResponse> fail(final FailDeliveryCommand command) {
        return failDeliveryUseCase.execute(command);
    }

    @Override
    public Result<DeliveryResponse> getById(final GetDeliveryByIdQuery query) {
        return getDeliveryByIdUseCase.execute(query);
    }

    @Override
    public Result<DeliveryResponse> getByOrder(final GetDeliveryByOrderQuery query) {
        return getDeliveryByOrderUseCase.execute(query);
    }

    @Override
    public Result<PageResult<DeliveryResponse>> list(final ListDeliveriesQuery query) {
        return listDeliveriesUseCase.execute(query);
    }
}

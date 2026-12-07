package com.pizzify.delivery.application.facade;

import com.pizzify.delivery.application.common.CourierResponse;
import com.pizzify.delivery.application.courier.deactivate.DeactivateCourierCommand;
import com.pizzify.delivery.application.courier.deactivate.DeactivateCourierUseCase;
import com.pizzify.delivery.application.courier.get.GetCourierByIdQuery;
import com.pizzify.delivery.application.courier.get.GetCourierByIdUseCase;
import com.pizzify.delivery.application.courier.list.ListCouriersQuery;
import com.pizzify.delivery.application.courier.list.ListCouriersUseCase;
import com.pizzify.delivery.application.courier.register.RegisterCourierCommand;
import com.pizzify.delivery.application.courier.register.RegisterCourierUseCase;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CourierFacadeApplicationService implements CourierFacade {

    private final RegisterCourierUseCase registerCourierUseCase;
    private final DeactivateCourierUseCase deactivateCourierUseCase;
    private final GetCourierByIdUseCase getCourierByIdUseCase;
    private final ListCouriersUseCase listCouriersUseCase;

    @Override
    public Result<CourierResponse> register(final RegisterCourierCommand command) {
        return registerCourierUseCase.execute(command);
    }

    @Override
    public Result<CourierResponse> deactivate(final DeactivateCourierCommand command) {
        return deactivateCourierUseCase.execute(command);
    }

    @Override
    public Result<CourierResponse> getById(final GetCourierByIdQuery query) {
        return getCourierByIdUseCase.execute(query);
    }

    @Override
    public Result<PageResult<CourierResponse>> list(final ListCouriersQuery query) {
        return listCouriersUseCase.execute(query);
    }
}

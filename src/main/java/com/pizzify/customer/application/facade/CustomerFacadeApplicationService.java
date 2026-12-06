package com.pizzify.customer.application.facade;

import com.pizzify.customer.application.common.CustomerResponse;
import com.pizzify.customer.application.create.CreateCustomerCommand;
import com.pizzify.customer.application.create.CreateCustomerUseCase;
import com.pizzify.customer.application.deactivate.DeactivateCustomerCommand;
import com.pizzify.customer.application.deactivate.DeactivateCustomerUseCase;
import com.pizzify.customer.application.retrieve.get.GetCustomerByIdQuery;
import com.pizzify.customer.application.retrieve.get.GetCustomerByIdUseCase;
import com.pizzify.customer.application.retrieve.list.ListCustomersQuery;
import com.pizzify.customer.application.retrieve.list.ListCustomersUseCase;
import com.pizzify.customer.application.update.UpdateCustomerCommand;
import com.pizzify.customer.application.update.UpdateCustomerUseCase;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomerFacadeApplicationService implements CustomerFacade {

    private final CreateCustomerUseCase createCustomerUseCase;
    private final UpdateCustomerUseCase updateCustomerUseCase;
    private final DeactivateCustomerUseCase deactivateCustomerUseCase;
    private final GetCustomerByIdUseCase getCustomerByIdUseCase;
    private final ListCustomersUseCase listCustomersUseCase;

    @Override
    public Result<CustomerResponse> create(CreateCustomerCommand command) {
        return createCustomerUseCase.execute(command);
    }

    @Override
    public Result<CustomerResponse> update(UpdateCustomerCommand command) {
        return updateCustomerUseCase.execute(command);
    }

    @Override
    public Result<Void> deactivate(DeactivateCustomerCommand command) {
        return deactivateCustomerUseCase.execute(command);
    }

    @Override
    public Result<CustomerResponse> getById(GetCustomerByIdQuery query) {
        return getCustomerByIdUseCase.execute(query);
    }

    @Override
    public Result<PageResult<CustomerResponse>> list(ListCustomersQuery query) {
        return listCustomersUseCase.execute(query);
    }
}

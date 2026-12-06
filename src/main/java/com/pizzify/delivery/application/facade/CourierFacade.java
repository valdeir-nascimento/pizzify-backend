package com.pizzify.delivery.application.facade;

import com.pizzify.delivery.application.common.CourierResponse;
import com.pizzify.delivery.application.courier.deactivate.DeactivateCourierCommand;
import com.pizzify.delivery.application.courier.get.GetCourierByIdQuery;
import com.pizzify.delivery.application.courier.list.ListCouriersQuery;
import com.pizzify.delivery.application.courier.register.RegisterCourierCommand;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;

/**
 * Porta pública da gestão de <b>entregadores</b> no bounded context {@code delivery}: cadastrar, desativar
 * (remoção lógica) e consultar/listar. Responsabilidade distinta do ciclo de vida da entrega
 * ({@link DeliveryFacade}): o agregado {@code Courier} é pequeno e independente de {@code Delivery}
 * (referenciado por {@code courierId}). Só entregadores ativos podem ser atribuídos a um despacho.
 */
public interface CourierFacade {

    Result<CourierResponse> register(RegisterCourierCommand command);

    Result<CourierResponse> deactivate(DeactivateCourierCommand command);

    Result<CourierResponse> getById(GetCourierByIdQuery query);

    Result<PageResult<CourierResponse>> list(ListCouriersQuery query);
}

package com.pizzify.delivery.application.facade;

import com.pizzify.delivery.application.common.DeliveryResponse;
import com.pizzify.delivery.application.confirm.ConfirmDeliveryCommand;
import com.pizzify.delivery.application.dispatch.DispatchDeliveryCommand;
import com.pizzify.delivery.application.fail.FailDeliveryCommand;
import com.pizzify.delivery.application.register.RegisterDeliveryCommand;
import com.pizzify.delivery.application.retrieve.get.GetDeliveryByIdQuery;
import com.pizzify.delivery.application.retrieve.getbyorder.GetDeliveryByOrderQuery;
import com.pizzify.delivery.application.retrieve.list.ListDeliveriesQuery;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;

/**
 * Porta pública do ciclo de vida da <b>entrega</b> no bounded context {@code delivery}: registrar,
 * despachar/reespachar, concluir, falhar e consultar/listar. A gestão de <b>entregadores</b> é uma
 * responsabilidade distinta, em {@link CourierFacade}. A entrega é a verdade da logística; ao concluir,
 * sinaliza o pedido (order 005) a avançar de status pela ACL (DEL-INTEG-001), espelhando o elo
 * cozinha↔order.
 */
public interface DeliveryFacade {

    Result<DeliveryResponse> register(RegisterDeliveryCommand command);

    Result<DeliveryResponse> dispatch(DispatchDeliveryCommand command);

    Result<DeliveryResponse> confirmDelivery(ConfirmDeliveryCommand command);

    Result<DeliveryResponse> fail(FailDeliveryCommand command);

    Result<DeliveryResponse> getById(GetDeliveryByIdQuery query);

    Result<DeliveryResponse> getByOrder(GetDeliveryByOrderQuery query);

    Result<PageResult<DeliveryResponse>> list(ListDeliveriesQuery query);
}

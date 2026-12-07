package com.pizzify.customer.application.facade;

import com.pizzify.customer.application.common.CustomerResponse;
import com.pizzify.customer.application.retrieve.get.GetCustomerByIdQuery;
import com.pizzify.shared.application.Result;

/**
 * Porta pública estreita publicada pelo contexto {@code customer} para consulta de um cliente por id
 * (Open Host Service), oferecida a outros bounded contexts — por exemplo, o {@code notification} (012)
 * lendo nome/e-mail/telefone do cliente para montar o destinatário do aviso. Contrato estreito e agnóstico
 * de quem consome: expõe só a consulta por id, nunca {@code create}/{@code update}/{@code deactivate}/
 * {@code list}, que são do próprio customer (ver {@link CustomerFacade}). Espelha o
 * {@code OrderLookupFacade}/{@code ProductLookupFacade}.
 */
public interface CustomerLookupFacade {

    Result<CustomerResponse> getById(GetCustomerByIdQuery query);
}

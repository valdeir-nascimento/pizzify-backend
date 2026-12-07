package com.pizzify.product.application.facade;

import com.pizzify.product.application.common.ProductResponse;
import com.pizzify.product.application.retrieve.get.GetProductByIdQuery;
import com.pizzify.shared.application.Result;

/**
 * Porta pública estreita publicada pelo contexto Catálogo para consulta de um produto por id
 * (Open Host Service), oferecida a outros bounded contexts — por exemplo, o {@code inventory} (011)
 * validando a existência do produto ao definir a ficha técnica. Contrato estreito e agnóstico de quem
 * consome: expõe só a consulta por id, nunca {@code create}/{@code update}/{@code deactivate}, que são do
 * próprio catálogo (ver {@link ProductFacade}). Espelha o {@code OrderLookupFacade} do {@code order}.
 */
public interface ProductLookupFacade {

    Result<ProductResponse> getById(GetProductByIdQuery query);
}

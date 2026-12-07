package com.pizzify.delivery.application.courier.list;

import com.pizzify.delivery.application.common.CourierResponse;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Query;

public record ListCouriersQuery(int page, int size) implements Query<PageResult<CourierResponse>> {
}

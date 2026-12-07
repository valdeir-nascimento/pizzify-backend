package com.pizzify.delivery.domain.service;

import com.pizzify.delivery.domain.valueobject.CustomerContactSnapshot;
import com.pizzify.delivery.domain.valueobject.DeliveryAddressSnapshot;

public record ResolvedOrder(DeliveryAddressSnapshot address, CustomerContactSnapshot contact) {
}

package com.pizzify.order.domain.service;

import com.pizzify.order.domain.valueobject.Money;

public record ResolvedProduct(String name, Money unitPrice) {
}

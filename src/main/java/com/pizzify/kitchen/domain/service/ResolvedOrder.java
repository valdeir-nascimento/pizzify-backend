package com.pizzify.kitchen.domain.service;

import com.pizzify.kitchen.domain.aggregate.TicketItemDraft;

import java.util.List;

public record ResolvedOrder(List<TicketItemDraft> items) {
}

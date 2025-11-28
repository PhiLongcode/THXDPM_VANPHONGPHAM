package com.giadinh.gk_tkxdpm.domain.event;

import com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject.Money;
import com.giadinh.gk_tkxdpm.domain.entity.order.valueobject.OrderId;
import com.giadinh.gk_tkxdpm.domain.entity.user.valueobject.UserId;
import java.time.Instant;

public record OrderPlacedEvent(
        OrderId orderId,
        UserId userId,
        Money totalAmount,
        Instant occurredAt) implements DomainEvent {
    @Override
    public Instant occurredOn() {
        return occurredAt;
    }
}

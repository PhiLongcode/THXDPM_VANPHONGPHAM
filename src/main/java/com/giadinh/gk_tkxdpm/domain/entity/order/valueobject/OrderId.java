package com.giadinh.gk_tkxdpm.domain.entity.order.valueobject;

import java.util.UUID;

public record OrderId(String value) {
    public OrderId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("OrderId không được để trống");
        }
    }

    public static OrderId of(final String value) {
        return new OrderId(value);
    }

    public static OrderId newId() {
        return new OrderId(UUID.randomUUID().toString());
    }
}

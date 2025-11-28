package com.giadinh.gk_tkxdpm.application.usecase;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record PlaceOrderResponse(
        String orderId,
        String userId,
        List<OrderItemDto> items,
        String status,
        ShippingAddressDto shippingAddress,
        BigDecimal totalAmount,
        Instant createdAt) {
    public record OrderItemDto(
            String productId,
            String productName,
            int quantity,
            BigDecimal unitPrice,
            BigDecimal lineTotal) {
    }

    public record ShippingAddressDto(
            String recipientName,
            String phoneNumber,
            String fullAddress) {
    }
}

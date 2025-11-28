package com.giadinh.gk_tkxdpm.application.usecase;

/**
 * Internal DTO - chỉ dùng trong Application layer
 * DTO chỉ chứa data, không có business logic
 * Validation được xử lý ở Service layer
 */
public final class AddItemToCartRequest {
    public final String userId;
    public final String productId;
    public final String quantity;

    public AddItemToCartRequest(final String userId, final String productId, final String quantity) {
        this.userId = userId;
        this.productId = productId;
        this.quantity = quantity;
    }
}

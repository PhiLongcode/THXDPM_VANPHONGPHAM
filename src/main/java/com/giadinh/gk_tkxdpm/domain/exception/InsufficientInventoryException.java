package com.giadinh.gk_tkxdpm.domain.exception;

import com.giadinh.gk_tkxdpm.domain.entity.product.valueobject.ProductId;

public final class InsufficientInventoryException extends DomainException {
    public InsufficientInventoryException(final ProductId productId, final int remaining) {
        super("Chỉ còn " + remaining + " sản phẩm trong kho cho " + productId.value());
    }
}


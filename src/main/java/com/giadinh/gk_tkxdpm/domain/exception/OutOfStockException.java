package com.giadinh.gk_tkxdpm.domain.exception;

import com.giadinh.gk_tkxdpm.domain.entity.product.valueobject.ProductId;

public final class OutOfStockException extends DomainException {
    public OutOfStockException(final ProductId productId) {
        super("Sản phẩm " + productId.value() + " đã hết hàng");
    }
}


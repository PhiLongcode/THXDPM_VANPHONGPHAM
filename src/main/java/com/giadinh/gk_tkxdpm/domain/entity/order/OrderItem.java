package com.giadinh.gk_tkxdpm.domain.entity.order;

import com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject.Money;
import com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject.Quantity;
import com.giadinh.gk_tkxdpm.domain.entity.product.valueobject.ProductId;

public final class OrderItem {
    private final ProductId productId;
    private final Quantity quantity;
    private final Money unitPrice;
    private final String productName;

    private OrderItem(
            final ProductId productId,
            final Quantity quantity,
            final Money unitPrice,
            final String productName) {
        this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.productName = productName;
    }

    public static OrderItem create(
            final ProductId productId,
            final Quantity quantity,
            final Money unitPrice,
            final String productName) {
        return new OrderItem(productId, quantity, unitPrice, productName);
    }

    public ProductId productId() {
        return productId;
    }

    public Quantity quantity() {
        return quantity;
    }

    public Money unitPrice() {
        return unitPrice;
    }

    public String productName() {
        return productName;
    }

    public Money lineTotal() {
        return unitPrice.multiply(quantity.value());
    }
}

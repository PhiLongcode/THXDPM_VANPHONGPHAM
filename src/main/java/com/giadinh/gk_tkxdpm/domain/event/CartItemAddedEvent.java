package com.giadinh.gk_tkxdpm.domain.event;

import com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject.CartId;
import com.giadinh.gk_tkxdpm.domain.entity.product.valueobject.ProductId;
import com.giadinh.gk_tkxdpm.domain.entity.user.valueobject.UserId;
import java.time.Instant;

public final class CartItemAddedEvent implements DomainEvent {
    private final CartId cartId;
    private final UserId userId;
    private final ProductId productId;
    private final int quantity;
    private final Instant occurredOn = Instant.now();

    public CartItemAddedEvent(final CartId cartId, final UserId userId, final ProductId productId, final int quantity) {
        this.cartId = cartId;
        this.userId = userId;
        this.productId = productId;
        this.quantity = quantity;
    }

    public CartId cartId() {
        return cartId;
    }

    public UserId userId() {
        return userId;
    }

    public ProductId productId() {
        return productId;
    }

    public int quantity() {
        return quantity;
    }

    @Override
    public Instant occurredOn() {
        return occurredOn;
    }
}


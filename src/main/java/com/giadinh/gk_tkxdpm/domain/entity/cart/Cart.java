package com.giadinh.gk_tkxdpm.domain.entity.cart;

import com.giadinh.gk_tkxdpm.domain.event.CartItemAddedEvent;
import com.giadinh.gk_tkxdpm.domain.event.DomainEvent;
import com.giadinh.gk_tkxdpm.domain.exception.DomainException;
import com.giadinh.gk_tkxdpm.domain.exception.InsufficientInventoryException;
import com.giadinh.gk_tkxdpm.domain.exception.OutOfStockException;
import com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject.CartId;
import com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject.InventorySnapshot;
import com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject.Money;
import com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject.Quantity;
import com.giadinh.gk_tkxdpm.domain.entity.product.valueobject.ProductId;
import com.giadinh.gk_tkxdpm.domain.entity.user.valueobject.UserId;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class Cart {
    private final CartId id;
    private final UserId userId;
    private final Map<ProductId, CartItem> items;
    private final List<DomainEvent> domainEvents = new ArrayList<>();

    private Cart(final CartId id, final UserId userId, final Map<ProductId, CartItem> items) {
        this.id = id;
        this.userId = userId;
        this.items = items;
    }

    public static Cart create(final UserId userId) {
        return new Cart(CartId.newId(), userId, new LinkedHashMap<>());
    }

    public CartId id() {
        return id;
    }

    public UserId userId() {
        return userId;
    }

    public Collection<CartItem> items() {
        return items.values();
    }

    public CartItem addItem(final InventorySnapshot snapshot, final Quantity requestedQuantity) throws DomainException {
        if (!snapshot.canFulfill(requestedQuantity.value())) {
            if (snapshot.isOutOfStock()) {
                throw new OutOfStockException(snapshot.productId());
            }
            throw new InsufficientInventoryException(snapshot.productId(), snapshot.availableQuantity());
        }

        final CartItem existing = items.get(snapshot.productId());
        if (existing != null) {
            final int nextQuantity = existing.quantity().value() + requestedQuantity.value();
            if (nextQuantity > snapshot.availableQuantity()) {
                throw new InsufficientInventoryException(snapshot.productId(), snapshot.availableQuantity());
            }
            existing.increaseQuantity(requestedQuantity);
            registerEvent(snapshot.productId(), requestedQuantity.value());
            return existing;
        }

        final CartItem newItem = CartItem.create(
            snapshot.productId(), 
            requestedQuantity, 
            snapshot.unitPrice(),
            snapshot.taxRate()
        );
        items.put(snapshot.productId(), newItem);
        registerEvent(snapshot.productId(), requestedQuantity.value());
        return newItem;
    }

    /**
     * Tính tổng tiền giỏ hàng bao gồm thuế
     */
    public Money total() {
        return items.values().stream()
            .map(CartItem::lineTotal)
            .reduce(Money.ZERO, Money::add);
    }

    /**
     * Tính tổng tiền giỏ hàng chưa có thuế (subtotal)
     */
    public Money subtotal() {
        return items.values().stream()
            .map(CartItem::lineSubtotal)
            .reduce(Money.ZERO, Money::add);
    }

    /**
     * Tính tổng số tiền thuế của toàn bộ giỏ hàng
     */
    public Money totalTax() {
        return items.values().stream()
            .map(CartItem::lineTax)
            .reduce(Money.ZERO, Money::add);
    }

    public Optional<CartItem> findItem(final ProductId productId) {
        return Optional.ofNullable(items.get(productId));
    }

    public List<DomainEvent> pullEvents() {
        final List<DomainEvent> snapshot = List.copyOf(domainEvents);
        domainEvents.clear();
        return snapshot;
    }

    private void registerEvent(final ProductId productId, final int quantity) {
        domainEvents.add(new CartItemAddedEvent(id, userId, productId, quantity));
    }
}


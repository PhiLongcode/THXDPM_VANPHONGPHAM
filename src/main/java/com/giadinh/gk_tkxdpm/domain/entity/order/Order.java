package com.giadinh.gk_tkxdpm.domain.entity.order;

import com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject.Money;
import com.giadinh.gk_tkxdpm.domain.entity.order.valueobject.OrderId;
import com.giadinh.gk_tkxdpm.domain.entity.order.valueobject.OrderStatus;
import com.giadinh.gk_tkxdpm.domain.entity.order.valueobject.ShippingAddress;
import com.giadinh.gk_tkxdpm.domain.entity.user.valueobject.UserId;
import com.giadinh.gk_tkxdpm.domain.event.DomainEvent;
import com.giadinh.gk_tkxdpm.domain.event.OrderPlacedEvent;
import com.giadinh.gk_tkxdpm.domain.exception.InvalidOrderException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public final class Order {
    private final OrderId id;
    private final UserId userId;
    private final List<OrderItem> items;
    private OrderStatus status;
    private final ShippingAddress shippingAddress;
    private final Instant createdAt;
    private Instant updatedAt;
    private final List<DomainEvent> domainEvents = new ArrayList<>();

    private Order(
            final OrderId id,
            final UserId userId,
            final List<OrderItem> items,
            final OrderStatus status,
            final ShippingAddress shippingAddress,
            final Instant createdAt) {
        this.id = id;
        this.userId = userId;
        this.items = items;
        this.status = status;
        this.shippingAddress = shippingAddress;
        this.createdAt = createdAt;
        this.updatedAt = createdAt;
    }

    public static Order create(
            final UserId userId,
            final List<OrderItem> items,
            final ShippingAddress shippingAddress) throws InvalidOrderException {
        if (items == null || items.isEmpty()) {
            throw new InvalidOrderException("Đơn hàng phải có ít nhất một sản phẩm");
        }

        final Instant now = Instant.now();
        final Order order = new Order(
                OrderId.newId(),
                userId,
                new ArrayList<>(items),
                OrderStatus.PENDING,
                shippingAddress,
                now);

        order.registerEvent(new OrderPlacedEvent(order.id, userId, order.calculateTotal(), now));
        return order;
    }

    public OrderId id() {
        return id;
    }

    public UserId userId() {
        return userId;
    }

    public List<OrderItem> items() {
        return List.copyOf(items);
    }

    public OrderStatus status() {
        return status;
    }

    public ShippingAddress shippingAddress() {
        return shippingAddress;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }

    public Money calculateTotal() {
        return items.stream()
                .map(OrderItem::lineTotal)
                .reduce(Money.ZERO, Money::add);
    }

    public void changeStatus(final OrderStatus newStatus) throws InvalidOrderException {
        if (!status.canTransitionTo(newStatus)) {
            throw new InvalidOrderException(
                    String.format("Không thể chuyển trạng thái từ %s sang %s", status.displayName(),
                            newStatus.displayName()));
        }
        this.status = newStatus;
        this.updatedAt = Instant.now();
    }

    public void cancel() throws InvalidOrderException {
        if (status == OrderStatus.DELIVERED) {
            throw new InvalidOrderException("Không thể hủy đơn hàng đã giao");
        }
        if (status == OrderStatus.CANCELLED) {
            throw new InvalidOrderException("Đơn hàng đã được hủy trước đó");
        }
        this.status = OrderStatus.CANCELLED;
        this.updatedAt = Instant.now();
    }

    public List<DomainEvent> pullEvents() {
        final List<DomainEvent> snapshot = List.copyOf(domainEvents);
        domainEvents.clear();
        return snapshot;
    }

    private void registerEvent(final DomainEvent event) {
        domainEvents.add(event);
    }
}

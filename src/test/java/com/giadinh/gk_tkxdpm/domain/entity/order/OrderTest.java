package com.giadinh.gk_tkxdpm.domain.entity.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject.Money;
import com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject.Quantity;
import com.giadinh.gk_tkxdpm.domain.entity.order.valueobject.OrderStatus;
import com.giadinh.gk_tkxdpm.domain.entity.order.valueobject.ShippingAddress;
import com.giadinh.gk_tkxdpm.domain.entity.product.valueobject.ProductId;
import com.giadinh.gk_tkxdpm.domain.entity.user.valueobject.UserId;
import com.giadinh.gk_tkxdpm.domain.event.DomainEvent;
import com.giadinh.gk_tkxdpm.domain.event.OrderPlacedEvent;
import com.giadinh.gk_tkxdpm.domain.exception.InvalidOrderException;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OrderTest {

    private UserId userId;
    private ShippingAddress shippingAddress;
    private List<OrderItem> orderItems;

    @BeforeEach
    void setUp() {
        userId = UserId.of("user-123");
        shippingAddress = new ShippingAddress(
                "Nguyễn Văn A",
                "0901234567",
                "123 Lê Lợi",
                "Phường Bến Nghé",
                "Quận 1",
                "TP. Hồ Chí Minh",
                "700000");

        orderItems = List.of(
                OrderItem.create(
                        ProductId.of("SKU-1"),
                        Quantity.of(2),
                        Money.of(new BigDecimal("50.00")),
                        "Laptop Dell"),
                OrderItem.create(
                        ProductId.of("SKU-2"),
                        Quantity.of(1),
                        Money.of(new BigDecimal("30.00")),
                        "Mouse Logitech"));
    }

    @Test
    void create_shouldThrowException_whenItemsEmpty() {
        assertThrows(InvalidOrderException.class, () -> Order.create(userId, List.of(), shippingAddress));
    }

    @Test
    void create_shouldThrowException_whenItemsNull() {
        assertThrows(InvalidOrderException.class, () -> Order.create(userId, null, shippingAddress));
    }

    @Test
    void create_shouldCreateOrderWithPendingStatus() throws InvalidOrderException {
        final Order order = Order.create(userId, orderItems, shippingAddress);

        assertEquals(OrderStatus.PENDING, order.status());
        assertEquals(userId, order.userId());
        assertEquals(2, order.items().size());
        assertNotNull(order.id());
        assertNotNull(order.createdAt());
    }

    @Test
    void create_shouldCalculateTotalCorrectly() throws InvalidOrderException {
        final Order order = Order.create(userId, orderItems, shippingAddress);

        // (50 * 2) + (30 * 1) = 130
        assertEquals(0, order.calculateTotal().asBigDecimal().compareTo(new BigDecimal("130.00")));
    }

    @Test
    void create_shouldRegisterOrderPlacedEvent() throws InvalidOrderException {
        final Order order = Order.create(userId, orderItems, shippingAddress);

        final List<DomainEvent> events = order.pullEvents();
        assertEquals(1, events.size());
        assertTrue(events.get(0) instanceof OrderPlacedEvent);

        final OrderPlacedEvent event = (OrderPlacedEvent) events.get(0);
        assertEquals(order.id(), event.orderId());
        assertEquals(userId, event.userId());
    }

    @Test
    void changeStatus_shouldUpdateStatus_whenTransitionValid() throws InvalidOrderException {
        final Order order = Order.create(userId, orderItems, shippingAddress);

        order.changeStatus(OrderStatus.CONFIRMED);

        assertEquals(OrderStatus.CONFIRMED, order.status());
    }

    @Test
    void changeStatus_shouldThrowException_whenTransitionInvalid() throws InvalidOrderException {
        final Order order = Order.create(userId, orderItems, shippingAddress);

        assertThrows(InvalidOrderException.class, () -> order.changeStatus(OrderStatus.DELIVERED));
    }

    @Test
    void cancel_shouldChangeStatusToCancelled_whenNotDelivered() throws InvalidOrderException {
        final Order order = Order.create(userId, orderItems, shippingAddress);
        order.changeStatus(OrderStatus.CONFIRMED);

        order.cancel();

        assertEquals(OrderStatus.CANCELLED, order.status());
    }

    @Test
    void cancel_shouldThrowException_whenAlreadyDelivered() throws InvalidOrderException {
        final Order order = Order.create(userId, orderItems, shippingAddress);
        order.changeStatus(OrderStatus.CONFIRMED);
        order.changeStatus(OrderStatus.PROCESSING);
        order.changeStatus(OrderStatus.SHIPPED);
        order.changeStatus(OrderStatus.DELIVERED);

        assertThrows(InvalidOrderException.class, order::cancel);
    }

    @Test
    void cancel_shouldThrowException_whenAlreadyCancelled() throws InvalidOrderException {
        final Order order = Order.create(userId, orderItems, shippingAddress);
        order.cancel();

        assertThrows(InvalidOrderException.class, order::cancel);
    }

    @Test
    void shippingAddress_shouldFormatFullAddressCorrectly() {
        final String fullAddress = shippingAddress.fullAddress();

        assertTrue(fullAddress.contains("123 Lê Lợi"));
        assertTrue(fullAddress.contains("Phường Bến Nghé"));
        assertTrue(fullAddress.contains("Quận 1"));
        assertTrue(fullAddress.contains("TP. Hồ Chí Minh"));
    }
}

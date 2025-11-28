package com.giadinh.gk_tkxdpm.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.giadinh.gk_tkxdpm.application.port.output.CartRepository;
import com.giadinh.gk_tkxdpm.application.port.output.InventoryGateway;
import com.giadinh.gk_tkxdpm.application.port.output.OrderRepository;
import com.giadinh.gk_tkxdpm.application.usecase.PlaceOrderRequest;
import com.giadinh.gk_tkxdpm.application.usecase.PlaceOrderResponse;
import com.giadinh.gk_tkxdpm.domain.Result;
import com.giadinh.gk_tkxdpm.domain.entity.cart.Cart;
import com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject.CartId;
import com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject.InventorySnapshot;
import com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject.Money;
import com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject.Quantity;
import com.giadinh.gk_tkxdpm.domain.entity.order.Order;
import com.giadinh.gk_tkxdpm.domain.entity.order.valueobject.OrderId;
import com.giadinh.gk_tkxdpm.domain.entity.product.valueobject.ProductId;
import com.giadinh.gk_tkxdpm.domain.entity.user.valueobject.UserId;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PlaceOrderServiceTest {

    private InMemoryCartRepository cartRepository;
    private InMemoryOrderRepository orderRepository;
    private StubInventoryGateway inventoryGateway;
    private PlaceOrderService service;

    @BeforeEach
    void setUp() {
        cartRepository = new InMemoryCartRepository();
        orderRepository = new InMemoryOrderRepository();
        inventoryGateway = new StubInventoryGateway();
        service = new PlaceOrderService(cartRepository, orderRepository, inventoryGateway);
    }

    @Test
    void execute_shouldReturnSuccess_whenCartHasItemsAndInventoryAvailable() {
        // Given: Có cart với items
        final UserId userId = UserId.of("user-1");
        final Cart cart = Cart.create(userId);
        final ProductId productId = ProductId.of("SKU-1");
        final InventorySnapshot snapshot = new InventorySnapshot(
                productId,
                10,
                Money.of(new BigDecimal("50.00")),
                "Laptop Dell");

        inventoryGateway.store(productId, 10, Money.of(new BigDecimal("50.00")), "Laptop Dell");
        cart.addItem(snapshot, Quantity.of(2));
        cartRepository.save(cart);

        final PlaceOrderRequest request = new PlaceOrderRequest(
                userId.value(),
                null,
                new PlaceOrderRequest.ShippingAddressDto(
                        "Nguyễn Văn A",
                        "0901234567",
                        "123 Lê Lợi",
                        "Phường Bến Nghé",
                        "Quận 1",
                        "TP. Hồ Chí Minh",
                        "700000"));

        // When
        final Result<PlaceOrderResponse> result = service.execute(request);

        // Then
        assertTrue(result.isSuccess());
        final PlaceOrderResponse response = result.payload().orElseThrow();
        assertEquals(userId.value(), response.userId());
        assertEquals(1, response.items().size());
        assertEquals(0, response.totalAmount().compareTo(new BigDecimal("100.00")));
        assertEquals("Chờ xác nhận", response.status());

        // Verify order saved
        final Order savedOrder = orderRepository.findById(OrderId.of(response.orderId())).orElseThrow();
        assertEquals(1, savedOrder.items().size());
    }

    @Test
    void execute_shouldReturnFailure_whenCartIsEmpty() {
        final UserId userId = UserId.of("user-2");
        final Cart emptyCart = Cart.create(userId);
        cartRepository.save(emptyCart);

        final PlaceOrderRequest request = new PlaceOrderRequest(
                userId.value(),
                null,
                new PlaceOrderRequest.ShippingAddressDto(
                        "Nguyễn Văn B",
                        "0901234568",
                        "456 Hai Bà Trưng",
                        "Phường Đa Kao",
                        "Quận 1",
                        "TP. Hồ Chí Minh",
                        "700000"));

        final Result<PlaceOrderResponse> result = service.execute(request);

        assertFalse(result.isSuccess());
        assertTrue(result.errorMessage().orElse("").contains("trống"));
    }

    @Test
    void execute_shouldReturnFailure_whenInventoryInsufficient() {
        final UserId userId = UserId.of("user-3");
        final Cart cart = Cart.create(userId);
        final ProductId productId = ProductId.of("SKU-2");

        // Cart có 5 items nhưng inventory chỉ còn 3
        inventoryGateway.store(productId, 5, Money.of(new BigDecimal("30.00")), "Mouse Logitech");
        final InventorySnapshot snapshot = new InventorySnapshot(
                productId,
                5,
                Money.of(new BigDecimal("30.00")),
                "Mouse Logitech");
        cart.addItem(snapshot, Quantity.of(5));
        cartRepository.save(cart);

        // Giảm inventory xuống còn 3
        inventoryGateway.store(productId, 3, Money.of(new BigDecimal("30.00")), "Mouse Logitech");

        final PlaceOrderRequest request = new PlaceOrderRequest(
                userId.value(),
                null,
                new PlaceOrderRequest.ShippingAddressDto(
                        "Trần Thị C",
                        "0901234569",
                        "789 Nguyễn Huệ",
                        "Phường Bến Nghé",
                        "Quận 1",
                        "TP. Hồ Chí Minh",
                        "700000"));

        final Result<PlaceOrderResponse> result = service.execute(request);

        assertFalse(result.isSuccess());
        assertTrue(result.errorMessage().orElse("").contains("không đủ số lượng"));
    }

    @Test
    void execute_shouldUseCartId_whenProvidedInsteadOfUserId() {
        final UserId userId = UserId.of("user-4");
        final Cart cart = Cart.create(userId);
        final ProductId productId = ProductId.of("SKU-3");

        inventoryGateway.store(productId, 20, Money.of(new BigDecimal("15.00")), "Keyboard");
        final InventorySnapshot snapshot = new InventorySnapshot(
                productId,
                20,
                Money.of(new BigDecimal("15.00")),
                "Keyboard");
        cart.addItem(snapshot, Quantity.of(1));
        cartRepository.save(cart);

        final PlaceOrderRequest request = new PlaceOrderRequest(
                null,
                cart.id().value(),
                new PlaceOrderRequest.ShippingAddressDto(
                        "Lê Văn D",
                        "0901234570",
                        "321 Võ Văn Tần",
                        "Phường 5",
                        "Quận 3",
                        "TP. Hồ Chí Minh",
                        "700000"));

        final Result<PlaceOrderResponse> result = service.execute(request);

        assertTrue(result.isSuccess());
        assertEquals(userId.value(), result.payload().orElseThrow().userId());
    }

    // Test Doubles
    private static class InMemoryCartRepository implements CartRepository {
        private final Map<String, Cart> cartsByUser = new HashMap<>();
        private final Map<String, Cart> cartsById = new HashMap<>();

        @Override
        public Optional<Cart> findById(final CartId cartId) {
            return Optional.ofNullable(cartsById.get(cartId.value()));
        }

        @Override
        public Optional<Cart> findByUserId(final UserId userId) {
            return Optional.ofNullable(cartsByUser.get(userId.value()));
        }

        @Override
        public Cart save(final Cart cart) {
            cartsByUser.put(cart.userId().value(), cart);
            cartsById.put(cart.id().value(), cart);
            return cart;
        }
    }

    private static class InMemoryOrderRepository implements OrderRepository {
        private final Map<String, Order> ordersById = new HashMap<>();
        private final Map<String, List<Order>> ordersByUserId = new HashMap<>();

        @Override
        public Optional<Order> findById(final OrderId orderId) {
            return Optional.ofNullable(ordersById.get(orderId.value()));
        }

        @Override
        public List<Order> findByUserId(final UserId userId) {
            return ordersByUserId.getOrDefault(userId.value(), List.of());
        }

        @Override
        public Order save(final Order order) {
            ordersById.put(order.id().value(), order);
            ordersByUserId.computeIfAbsent(order.userId().value(), k -> new ArrayList<>()).add(order);
            return order;
        }
    }

    private static class StubInventoryGateway implements InventoryGateway {
        private final Map<String, InventorySnapshot> inventory = new HashMap<>();

        @Override
        public Optional<InventorySnapshot> fetch(final ProductId productId) {
            return Optional.ofNullable(inventory.get(productId.value()));
        }

        void store(final ProductId productId, final int qty, final Money price, final String productName) {
            inventory.put(productId.value(), new InventorySnapshot(productId, qty, price, productName));
        }
    }
}

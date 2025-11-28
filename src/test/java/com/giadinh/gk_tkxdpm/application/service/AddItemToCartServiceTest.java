package com.giadinh.gk_tkxdpm.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.giadinh.gk_tkxdpm.application.port.output.CartRepository;
import com.giadinh.gk_tkxdpm.application.port.output.InventoryGateway;
import com.giadinh.gk_tkxdpm.application.usecase.AddItemToCartRequest;
import com.giadinh.gk_tkxdpm.application.usecase.AddItemToCartResponse;
import com.giadinh.gk_tkxdpm.domain.Result;
import com.giadinh.gk_tkxdpm.domain.entity.cart.Cart;
import com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject.CartId;
import com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject.InventorySnapshot;
import com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject.Money;
import com.giadinh.gk_tkxdpm.domain.entity.product.valueobject.ProductId;
import com.giadinh.gk_tkxdpm.domain.entity.user.valueobject.UserId;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AddItemToCartServiceTest {

    private InMemoryCartRepository cartRepository;
    private StubInventoryGateway inventoryGateway;
    private AddItemToCartService service;

    @BeforeEach
    void setUp() {
        cartRepository = new InMemoryCartRepository();
        inventoryGateway = new StubInventoryGateway();
        service = new AddItemToCartService(cartRepository, inventoryGateway);
    }

    @Test
    void kichBan1_shouldReturnFailure_whenProductOutOfStock() {
        // Kịch bản 1: Sản phẩm không còn trong kho (quantity = 0)
        // Flow: 1 -> 2 -> 3 -> 4
        inventoryGateway.store(ProductId.of("SKU-OUT"), 0, Money.of(new BigDecimal("10.00")), "Sản phẩm hết hàng");
        final AddItemToCartRequest request = new AddItemToCartRequest("user-1", "SKU-OUT", "1");

        final Result<AddItemToCartResponse> result = service.execute(request);

        assertFalse(result.isSuccess());
        assertTrue(result.errorMessage().orElse("").contains("hết hàng"));
    }

    @Test
    void kichBan2_shouldReturnFailure_whenInsufficientInventory() {
        // Kịch bản 2: Sản phẩm còn trong kho nhưng số lượng ít hơn số lượng user chỉ định
        // Flow: 1 -> 2.1 -> 2.2 -> 3 -> 4
        inventoryGateway.store(ProductId.of("SKU-LOW"), 2, Money.of(new BigDecimal("15.00")), "Sản phẩm ít hàng");
        final AddItemToCartRequest request = new AddItemToCartRequest("user-1", "SKU-LOW", "5");

        final Result<AddItemToCartResponse> result = service.execute(request);

        assertFalse(result.isSuccess());
        assertTrue(result.errorMessage().orElse("").contains("Chỉ còn") || result.errorMessage().orElse("").contains("không đủ"));
    }

    @Test
    void kichBan3_shouldReturnSuccess_whenSufficientInventory() {
        // Kịch bản 3: Sản phẩm còn trong kho và có số lượng >= số lượng user chỉ định
        // Flow: 1 -> 2.2.1 -> 2.2.2 -> 2.2.3 -> 3 -> 4
        // Step 2.2.1: Số lượng trong kho >= số lượng user chỉ định
        // Step 2.2.2: Cộng dồn số lượng nếu là sản phẩm trùng với sản phẩm có trong giỏ hàng
        // Step 2.2.3: Tính tổng tiền trong giỏ hàng
        inventoryGateway.store(ProductId.of("SKU-1"), 10, Money.of(new BigDecimal("12.00")), "Sản phẩm A");
        
        // Lần 1: Thêm sản phẩm mới
        final AddItemToCartRequest first = new AddItemToCartRequest("user-1", "SKU-1", "2");
        final Result<AddItemToCartResponse> firstResult = service.execute(first);
        
        assertTrue(firstResult.isSuccess());
        assertEquals("24.00", firstResult.payload().orElseThrow().total); // 2 * 12.00 = 24.00
        assertEquals("1", firstResult.payload().orElseThrow().itemCount);
        assertEquals("2", firstResult.payload().orElseThrow().items.get(0).quantity);
        
        // Lần 2: Thêm cùng sản phẩm (Step 2.2.2: Cộng dồn số lượng)
        final AddItemToCartRequest second = new AddItemToCartRequest("user-1", "SKU-1", "1");
        final Result<AddItemToCartResponse> secondResult = service.execute(second);
        
        assertTrue(secondResult.isSuccess());
        // Step 2.2.3: Tính tổng tiền trong giỏ hàng
        assertEquals("36.00", secondResult.payload().orElseThrow().total); // 3 * 12.00 = 36.00
        assertEquals("1", secondResult.payload().orElseThrow().itemCount); // Vẫn 1 loại sản phẩm
        assertEquals("3", secondResult.payload().orElseThrow().items.get(0).quantity); // 2 + 1 = 3
    }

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

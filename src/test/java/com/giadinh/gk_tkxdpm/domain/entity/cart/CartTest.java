package com.giadinh.gk_tkxdpm.domain.entity.cart;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.giadinh.gk_tkxdpm.domain.exception.InsufficientInventoryException;
import com.giadinh.gk_tkxdpm.domain.exception.OutOfStockException;
import com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject.InventorySnapshot;
import com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject.Money;
import com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject.Quantity;
import com.giadinh.gk_tkxdpm.domain.entity.product.valueobject.ProductId;
import com.giadinh.gk_tkxdpm.domain.entity.user.valueobject.UserId;
import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CartTest {

    private Cart cart;
    private ProductId productId;

    @BeforeEach
    void setUp() {
        cart = Cart.create(UserId.of("user-1"));
        productId = ProductId.of("SKU-1");
    }

    @Test
    void kichBan1_shouldThrow_whenInventoryIsEmpty() {
        // Kịch bản 1: Sản phẩm không còn trong kho (quantity = 0)
        // Flow: 1 -> 2 -> 3 -> 4
        final InventorySnapshot snapshot = new InventorySnapshot(productId, 0, Money.of(new BigDecimal("10.00")), "Sản phẩm hết hàng");

        assertThrows(OutOfStockException.class, () -> cart.addItem(snapshot, Quantity.of(1)));
    }

    @Test
    void kichBan2_shouldThrow_whenInsufficientInventory() {
        // Kịch bản 2: Sản phẩm còn trong kho nhưng số lượng ít hơn số lượng user chỉ định
        // Flow: 1 -> 2.1 -> 2.2 -> 3 -> 4
        // Case 1: Thêm mới nhưng số lượng vượt quá tồn kho
        final InventorySnapshot snapshot1 = new InventorySnapshot(productId, 1, Money.of(new BigDecimal("10.00")), "Sản phẩm ít hàng");
        assertThrows(InsufficientInventoryException.class, () -> cart.addItem(snapshot1, Quantity.of(2)));

        // Case 2: Tăng số lượng nhưng tổng vượt quá tồn kho
        final Cart cart2 = Cart.create(UserId.of("user-2"));
        final InventorySnapshot snapshot2 = new InventorySnapshot(productId, 3, Money.of(new BigDecimal("10.00")), "Sản phẩm C");
        cart2.addItem(snapshot2, Quantity.of(2)); // Đã có 2 items
        // Cố gắng thêm 2 nữa → tổng = 4 > 3 (inventory)
        assertThrows(InsufficientInventoryException.class, () -> cart2.addItem(snapshot2, Quantity.of(2)));
    }

    @Test
    void kichBan3_shouldAddItem_whenSufficientInventory() {
        // Kịch bản 3: Sản phẩm còn trong kho và có số lượng >= số lượng user chỉ định
        // Flow: 1 -> 2.2.1 -> 2.2.2 -> 2.2.3 -> 3 -> 4
        // Step 2.2.1: Số lượng trong kho >= số lượng user chỉ định
        // Step 2.2.2: Cộng dồn số lượng nếu là sản phẩm trùng với sản phẩm có trong giỏ hàng
        // Step 2.2.3: Tính tổng tiền trong giỏ hàng
        final InventorySnapshot snapshot = new InventorySnapshot(productId, 5, Money.of(new BigDecimal("15.00")), "Sản phẩm A");

        // Lần 1: Thêm sản phẩm mới (Step 2.2.1)
        cart.addItem(snapshot, Quantity.of(2));
        assertEquals(1, cart.items().size());
        assertEquals(2, cart.findItem(productId).orElseThrow().quantity().value());
        // Step 2.2.3: Tính tổng tiền trong giỏ hàng
        assertEquals(0, cart.total().asBigDecimal().compareTo(new BigDecimal("30.00"))); // 2 * 15.00 = 30.00

        // Lần 2: Thêm cùng sản phẩm (Step 2.2.2: Cộng dồn số lượng)
        cart.addItem(snapshot, Quantity.of(1));
        assertTrue(cart.findItem(productId).isPresent());
        assertEquals(3, cart.findItem(productId).orElseThrow().quantity().value()); // 2 + 1 = 3
        // Step 2.2.3: Tính tổng tiền trong giỏ hàng
        assertEquals(0, cart.total().asBigDecimal().compareTo(new BigDecimal("45.00"))); // 3 * 15.00 = 45.00
        
    }
}


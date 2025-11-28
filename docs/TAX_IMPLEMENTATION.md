# Implementation: Thuế suất khác nhau cho mỗi sản phẩm

## Tổng quan

Hệ thống đã được mở rộng để hỗ trợ **thuế suất khác nhau cho mỗi sản phẩm**. Mỗi sản phẩm có thể có thuế suất riêng (ví dụ: 0%, 5%, 10%, 20%).

---

## 1. TaxRate.java - Value Object

### Mô tả
Value Object đại diện cho thuế suất, đảm bảo tính chính xác và immutability.

### Business Rules

1. **Validation**:
   - Thuế suất không được âm
   - Thuế suất không được vượt quá 100% (1.00)
   - Làm tròn đến 4 chữ số thập phân

2. **Cách sử dụng**:
   ```java
   // Tạo từ BigDecimal (0.10 = 10%)
   TaxRate rate1 = TaxRate.of(new BigDecimal("0.10"));
   
   // Tạo từ phần trăm (10 = 10%)
   TaxRate rate2 = TaxRate.percentage(10);
   
   // Không thuế
   TaxRate rate3 = TaxRate.ZERO;
   ```

3. **Business Methods**:
   - `calculateTax(Money amount)`: Tính số tiền thuế
   - `applyTo(Money amount)`: Tính tổng tiền bao gồm thuế

### Ví dụ
```java
TaxRate vat10 = TaxRate.percentage(10); // 10% VAT
Money price = Money.of(new BigDecimal("100.00"));

Money tax = vat10.calculateTax(price);        // 10.00
Money total = vat10.applyTo(price);           // 110.00
```

---

## 2. InventorySnapshot.java - Thêm thuế suất

### Thay đổi
- Thêm field `taxRate` vào snapshot
- Thuế suất được lưu tại thời điểm snapshot (giống như price snapshot)

### Business Rule
- **Tax Snapshot**: Thuế suất được "đóng băng" tại thời điểm thêm vào giỏ hàng
- Nếu thuế suất thay đổi sau đó, giỏ hàng vẫn giữ thuế suất cũ

### Ví dụ sử dụng
```java
// Sản phẩm có VAT 10%
InventorySnapshot snapshot = new InventorySnapshot(
    productId,
    10,  // availableQuantity
    Money.of(new BigDecimal("100.00")),  // unitPrice
    "Sản phẩm A",
    TaxRate.percentage(10)  // 10% VAT
);

// Sản phẩm không có thuế
InventorySnapshot snapshot2 = new InventorySnapshot(
    productId2,
    5,
    Money.of(new BigDecimal("50.00")),
    "Sản phẩm B",
    TaxRate.ZERO  // 0% tax
);
```

---

## 3. CartItem.java - Tính thuế cho từng dòng

### Thay đổi
- Thêm field `taxRate` (snapshot thuế suất)
- Thêm các methods tính toán:

### Business Methods

1. **`lineSubtotal()`**: Tổng tiền dòng chưa có thuế
   ```java
   Money subtotal = cartItem.lineSubtotal();
   // = unitPrice × quantity
   ```

2. **`lineTax()`**: Số tiền thuế của dòng
   ```java
   Money tax = cartItem.lineTax();
   // = lineSubtotal() × taxRate
   ```

3. **`lineTotal()`**: Tổng tiền dòng bao gồm thuế
   ```java
   Money total = cartItem.lineTotal();
   // = lineSubtotal() + lineTax()
   // = lineSubtotal() × (1 + taxRate)
   ```

### Ví dụ
```java
// Sản phẩm: 100.00, số lượng: 2, thuế: 10%
CartItem item = CartItem.create(
    productId,
    Quantity.of(2),
    Money.of(new BigDecimal("100.00")),
    TaxRate.percentage(10)
);

Money subtotal = item.lineSubtotal();  // 200.00 (100 × 2)
Money tax = item.lineTax();           // 20.00 (200 × 10%)
Money total = item.lineTotal();       // 220.00 (200 + 20)
```

---

## 4. Cart.java - Tính tổng thuế của giỏ hàng

### Thay đổi
- `total()`: Vẫn tính tổng bao gồm thuế (không thay đổi behavior)
- Thêm `subtotal()`: Tổng tiền chưa có thuế
- Thêm `totalTax()`: Tổng số tiền thuế

### Business Methods

1. **`subtotal()`**: Tổng tiền giỏ hàng chưa có thuế
   ```java
   Money subtotal = cart.subtotal();
   // = Σ(lineSubtotal của tất cả items)
   ```

2. **`totalTax()`**: Tổng số tiền thuế
   ```java
   Money totalTax = cart.totalTax();
   // = Σ(lineTax của tất cả items)
   ```

3. **`total()`**: Tổng tiền bao gồm thuế
   ```java
   Money total = cart.total();
   // = subtotal() + totalTax()
   // = Σ(lineTotal của tất cả items)
   ```

### Ví dụ
```java
// Giỏ hàng có 2 sản phẩm:
// - Sản phẩm A: 100.00 × 2, thuế 10% → 220.00
// - Sản phẩm B: 50.00 × 1, thuế 0% → 50.00

Money subtotal = cart.subtotal();  // 250.00 (200 + 50)
Money totalTax = cart.totalTax();  // 20.00 (chỉ từ sản phẩm A)
Money total = cart.total();         // 270.00 (250 + 20)
```

---

## 5. Cập nhật InventoryGateway

### Ví dụ: InMemoryInventoryGateway với thuế

```java
public class InMemoryInventoryGateway implements InventoryGateway {
    private final Map<String, InventorySnapshot> inventory = new ConcurrentHashMap<>();

    public InMemoryInventoryGateway() {
        // Sản phẩm có VAT 10%
        inventory.put("SKU-1", new InventorySnapshot(
            ProductId.of("SKU-1"), 
            5, 
            Money.of(new BigDecimal("50.00")),
            "Sản phẩm A",
            TaxRate.percentage(10)  // 10% VAT
        ));
        
        // Sản phẩm không có thuế
        inventory.put("SKU-2", new InventorySnapshot(
            ProductId.of("SKU-2"), 
            0, 
            Money.of(new BigDecimal("15.00")),
            "Sản phẩm B",
            TaxRate.ZERO  // 0% tax
        ));
        
        // Sản phẩm có thuế đặc biệt 5%
        inventory.put("SKU-3", new InventorySnapshot(
            ProductId.of("SKU-3"), 
            10, 
            Money.of(new BigDecimal("200.00")),
            "Sản phẩm C",
            TaxRate.percentage(5)  // 5% tax
        ));
    }
}
```

---

## 6. Backward Compatibility

### Constructor cũ vẫn hoạt động
Các constructor cũ không có `taxRate` vẫn hoạt động, tự động sử dụng `TaxRate.ZERO`:

```java
// Constructor cũ - vẫn hoạt động (taxRate = 0%)
new InventorySnapshot(productId, qty, price);
new InventorySnapshot(productId, qty, price, productName);

// Constructor mới - có thuế
new InventorySnapshot(productId, qty, price, productName, taxRate);
```

---

## 7. Business Rules Summary

1. ✅ **Mỗi sản phẩm có thuế suất riêng**: Được lưu trong `InventorySnapshot`
2. ✅ **Tax Snapshot**: Thuế suất được "đóng băng" tại thời điểm thêm vào giỏ
3. ✅ **Tính thuế chính xác**: Sử dụng `BigDecimal` để tránh lỗi làm tròn
4. ✅ **Tách biệt subtotal và tax**: Có thể xem riêng tiền chưa thuế và tiền thuế
5. ✅ **Tổng hợp thuế**: Tổng thuế = tổng của thuế từng dòng

---

## 8. Ví dụ thực tế

### Scenario: Giỏ hàng với nhiều sản phẩm có thuế khác nhau

```java
// Sản phẩm 1: Áo thun, 100.00, số lượng 2, VAT 10%
InventorySnapshot shirt = new InventorySnapshot(
    ProductId.of("SHIRT-001"),
    10,
    Money.of(new BigDecimal("100.00")),
    "Áo thun nam",
    TaxRate.percentage(10)
);

// Sản phẩm 2: Sách, 50.00, số lượng 1, VAT 0% (miễn thuế)
InventorySnapshot book = new InventorySnapshot(
    ProductId.of("BOOK-001"),
    5,
    Money.of(new BigDecimal("50.00")),
    "Sách giáo khoa",
    TaxRate.ZERO
);

// Thêm vào giỏ hàng
Cart cart = Cart.create(UserId.of("user-1"));
cart.addItem(shirt, Quantity.of(2));
cart.addItem(book, Quantity.of(1));

// Kết quả:
// Subtotal: 250.00 (200 + 50)
// Tax: 20.00 (chỉ từ áo thun: 200 × 10%)
// Total: 270.00 (250 + 20)
```

---

## 9. Testing

### Test với thuế suất khác nhau

```java
@Test
void cart_shouldCalculateTaxCorrectly_whenItemsHaveDifferentTaxRates() {
    Cart cart = Cart.create(UserId.of("user-1"));
    
    // Sản phẩm có VAT 10%
    InventorySnapshot item1 = new InventorySnapshot(
        ProductId.of("SKU-1"),
        10,
        Money.of(new BigDecimal("100.00")),
        "Sản phẩm A",
        TaxRate.percentage(10)
    );
    
    // Sản phẩm không có thuế
    InventorySnapshot item2 = new InventorySnapshot(
        ProductId.of("SKU-2"),
        5,
        Money.of(new BigDecimal("50.00")),
        "Sản phẩm B",
        TaxRate.ZERO
    );
    
    cart.addItem(item1, Quantity.of(2));  // 220.00 (200 + 20 tax)
    cart.addItem(item2, Quantity.of(1));  // 50.00 (50 + 0 tax)
    
    assertEquals(Money.of(new BigDecimal("250.00")), cart.subtotal());
    assertEquals(Money.of(new BigDecimal("20.00")), cart.totalTax());
    assertEquals(Money.of(new BigDecimal("270.00")), cart.total());
}
```

---

**Implementation này đảm bảo:**
- ✅ Mỗi sản phẩm có thuế suất riêng
- ✅ Tính toán chính xác (dùng BigDecimal)
- ✅ Backward compatible (constructor cũ vẫn hoạt động)
- ✅ Tuân thủ Clean Architecture và DDD


# Phân tích Use Case "Add to cart" - So sánh với Implementation

## Tổng quan

Use case trong hình có **3 kịch bản chính**. Dưới đây là so sánh chi tiết với implementation hiện tại.

---

## ✅ Kịch bản 1: Sản phẩm không còn trong kho

### Use Case Flow:
```
1. User nhấn vào nút thêm giỏ hàng
   ↓
2. Phần mềm kiểm tra không còn sản phẩm trong kho hàng
   ↓
3. Phản hồi cho user
   ↓
4. User thấy được phản hồi
```

### Implementation:

**1. User nhấn nút** ✅
- **Location**: `AddToCartController.addToCart()` (dòng 25-56)
- **Action**: Nhận HTTP POST request với `productId` và `quantity`

**2. Kiểm tra tồn kho** ✅
- **Location**: `Cart.addItem()` (dòng 50-55)
- **Code**:
```java
if (!snapshot.canFulfill(requestedQuantity.value())) {
    if (snapshot.isOutOfStock()) {
        throw new OutOfStockException(snapshot.productId());  // ✅ Kịch bản 1
    }
    throw new InsufficientInventoryException(...);
}
```

**3. Phản hồi cho user** ✅
- **Location**: `AddItemToCartService.execute()` (dòng 52-54)
- **Code**:
```java
catch (final DomainException ex) {
    return Result.<AddItemToCartResponse>fail(ex.getMessage());  // ✅ Trả về lỗi
}
```

**4. User thấy phản hồi** ✅
- **Location**: `AddToCartController.addToCart()` (dòng 53-55)
- **Response**: HTTP 400 Bad Request với message lỗi

**Test Coverage**: ✅
- `CartTest.addItem_shouldThrow_whenInventoryIsEmpty()` (dòng 31-37)

---

## ✅ Kịch bản 2: Sản phẩm còn trong kho nhưng số lượng ít hơn

### Use Case Flow:
```
1. User nhấn vào nút thêm giỏ hàng
   ↓
2.1. Sản phẩm còn trong kho
   ↓
2.2. Số lượng trong kho ít hơn số lượng chỉ định
   ↓
3. Phản hồi cho user
   ↓
4. User thấy được phản hồi
```

### Implementation:

**1. User nhấn nút** ✅
- Tương tự Kịch bản 1

**2.1. Sản phẩm còn trong kho** ✅
- **Location**: `Cart.addItem()` (dòng 50)
- **Logic**: `snapshot.canFulfill()` trả về `false` nhưng `snapshot.isOutOfStock()` trả về `false`

**2.2. Số lượng ít hơn** ✅
- **Location**: `Cart.addItem()` (dòng 50-55)
- **Code**:
```java
if (!snapshot.canFulfill(requestedQuantity.value())) {
    if (snapshot.isOutOfStock()) {
        throw new OutOfStockException(...);
    }
    throw new InsufficientInventoryException(...);  // ✅ Kịch bản 2
}
```

**Edge Case: Tăng số lượng vượt quá tồn kho** ✅
- **Location**: `Cart.addItem()` (dòng 58-62)
- **Code**:
```java
if (existing != null) {
    final int nextQuantity = existing.quantity().value() + requestedQuantity.value();
    if (nextQuantity > snapshot.availableQuantity()) {
        throw new InsufficientInventoryException(...);  // ✅ Edge case của Kịch bản 2
    }
}
```

**3-4. Phản hồi** ✅
- Tương tự Kịch bản 1

**Test Coverage**: ✅
- `CartTest.addItem_shouldThrow_whenRequestedQuantityExceedsInventory()` (dòng 39-45)
- `CartTest.addItem_shouldThrow_whenIncreasingExceedsInventory()` (dòng 82-91)

---

## ✅ Kịch bản 3: Sản phẩm còn trong kho và đủ số lượng

### Use Case Flow:
```
1. User nhấn vào nút thêm giỏ hàng
   ↓
2.2.1. Số lượng trong kho >= số lượng user chỉ định
   ↓
2.2.2. Cộng dồn số lượng nếu là sản phẩm trùng với sản phẩm có trong giỏ hàng
   ↓
2.2.3. Tính tổng tiền trong giỏ hàng
   ↓
3. Phản hồi cho user
   ↓
4. User thấy được phản hồi
```

### Implementation:

**1. User nhấn nút** ✅
- Tương tự các kịch bản trước

**2.2.1. Số lượng đủ** ✅
- **Location**: `Cart.addItem()` (dòng 50)
- **Logic**: `snapshot.canFulfill(requestedQuantity.value())` trả về `true`

**2.2.2. Cộng dồn số lượng** ✅
- **Location**: `Cart.addItem()` (dòng 57-66)
- **Code**:
```java
final CartItem existing = items.get(snapshot.productId());
if (existing != null) {
    final int nextQuantity = existing.quantity().value() + requestedQuantity.value();
    if (nextQuantity > snapshot.availableQuantity()) {
        throw new InsufficientInventoryException(...);
    }
    existing.increaseQuantity(requestedQuantity);  // ✅ Cộng dồn số lượng
    registerEvent(snapshot.productId(), requestedQuantity.value());
    return existing;
}
```

**2.2.3. Tính tổng tiền** ✅
- **Location**: `Cart.total()` (dòng 82-86)
- **Code**:
```java
public Money total() {
    return items.values().stream()
        .map(CartItem::lineTotal)  // Tính tổng từng dòng (bao gồm thuế)
        .reduce(Money.ZERO, Money::add);  // ✅ Tính tổng tiền
}
```

**3. Phản hồi cho user** ✅
- **Location**: `AddItemToCartService.persistAndMap()` (dòng 60-63)
- **Code**:
```java
private Result<AddItemToCartResponse> persistAndMap(final Cart cart) {
    final Cart saved = cartRepository.save(cart);
    return Result.ok(AddItemToCartResponse.from(saved));  // ✅ Trả về success
}
```

**4. User thấy phản hồi** ✅
- **Location**: `AddToCartController.addToCart()` (dòng 38-50)
- **Response**: HTTP 200 OK với thông tin giỏ hàng (cartId, itemCount, total, items)

**Test Coverage**: ✅
- `CartTest.addItem_shouldAddNewLine_whenSufficientInventory()` (dòng 47-61)
- `CartTest.addItem_shouldIncreaseExistingLine_whenWithinInventory()` (dòng 63-80)

---

## 📊 Bảng tổng hợp

| Kịch bản | Use Case Flow | Implementation | Test | Status |
|----------|---------------|----------------|------|--------|
| **1. Hết hàng** | 1→2→3→4 | ✅ `OutOfStockException` | ✅ | ✅ **ĐÚNG** |
| **2. Số lượng ít hơn** | 1→2.1→2.2→3→4 | ✅ `InsufficientInventoryException` | ✅ (2 tests) | ✅ **ĐÚNG** |
| **3. Đủ số lượng** | 1→2.2.1→2.2.2→2.2.3→3→4 | ✅ Cộng dồn + Tính tổng | ✅ (2 tests) | ✅ **ĐÚNG** |

---

## ✅ Kết luận

### Implementation đã đúng và đầy đủ:

1. ✅ **Kịch bản 1**: Xử lý hết hàng → `OutOfStockException`
2. ✅ **Kịch bản 2**: Xử lý số lượng không đủ → `InsufficientInventoryException` (bao gồm edge case tăng số lượng)
3. ✅ **Kịch bản 3**: 
   - ✅ Cộng dồn số lượng khi sản phẩm đã có trong giỏ
   - ✅ Tính tổng tiền trong giỏ hàng (bao gồm thuế)
   - ✅ Phản hồi thành công với đầy đủ thông tin

### Các điểm mạnh:

1. ✅ **Business Rules được enforce đúng**: Tất cả validation ở Domain layer
2. ✅ **Error Handling rõ ràng**: Mỗi kịch bản có exception riêng
3. ✅ **Test Coverage đầy đủ**: Mỗi kịch bản có ít nhất 1 test
4. ✅ **Edge Cases được xử lý**: Tăng số lượng vượt quá tồn kho
5. ✅ **Response đầy đủ**: Trả về cartId, itemCount, total, items

### Không có vấn đề gì cần sửa! ✅

---

## 📝 Lưu ý bổ sung

### Tính năng đã implement nhưng không có trong use case:

1. ✅ **Tax calculation**: Tính thuế cho từng sản phẩm (đã thêm sau)
2. ✅ **Domain Events**: Ghi nhận sự kiện khi thêm vào giỏ (`CartItemAddedEvent`)
3. ✅ **Guest user support**: Hỗ trợ user chưa đăng nhập (dùng session ID)

### Các bước trong use case đã được implement:

| Use Case Step | Implementation Location | Status |
|---------------|------------------------|--------|
| 1. User nhấn nút | `AddToCartController.addToCart()` | ✅ |
| 2. Kiểm tra tồn kho | `Cart.addItem()` + `InventorySnapshot` | ✅ |
| 2.1. Sản phẩm còn trong kho | `snapshot.canFulfill()` | ✅ |
| 2.2. Số lượng ít hơn | `InsufficientInventoryException` | ✅ |
| 2.2.1. Số lượng đủ | `snapshot.canFulfill()` | ✅ |
| 2.2.2. Cộng dồn số lượng | `existing.increaseQuantity()` | ✅ |
| 2.2.3. Tính tổng tiền | `Cart.total()` | ✅ |
| 3. Phản hồi cho user | `AddItemToCartService.execute()` | ✅ |
| 4. User thấy phản hồi | `AddToCartController` response | ✅ |

---

**Kết luận cuối cùng: Use case đã được implement đúng và đầy đủ! ✅**


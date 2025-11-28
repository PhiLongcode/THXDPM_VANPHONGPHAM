# Giải thích Nghiệp vụ (Business Logic) trong Domain Cart

## Tổng quan

Thư mục `cart` chứa **Aggregate Root** `Cart` và các **Value Objects** liên quan, đóng gói toàn bộ business logic của giỏ hàng theo nguyên tắc DDD (Domain-Driven Design).

---

## 1. Cart.java - Aggregate Root

### Vai trò
`Cart` là **Aggregate Root** - đối tượng quản lý toàn bộ giỏ hàng và đảm bảo tính nhất quán của dữ liệu.

### Nghiệp vụ chính

#### 1.1. Tạo giỏ hàng (`create`)
```java
public static Cart create(final UserId userId)
```
- **Nghiệp vụ**: Tạo giỏ hàng mới cho một người dùng
- **Business Rules**:
  - Mỗi giỏ hàng phải có ID duy nhất (tự động generate)
  - Mỗi giỏ hàng thuộc về một người dùng cụ thể
  - Giỏ hàng mới bắt đầu với danh sách sản phẩm rỗng

#### 1.2. Thêm sản phẩm vào giỏ hàng (`addItem`) - **CORE BUSINESS LOGIC**

```java
public CartItem addItem(final InventorySnapshot snapshot, final Quantity requestedQuantity)
```

**Nghiệp vụ**: Thêm sản phẩm vào giỏ hàng với các business rules nghiêm ngặt.

**Business Rules được enforce**:

1. **Kiểm tra tồn kho (Inventory Check)**:
   ```java
   if (!snapshot.canFulfill(requestedQuantity.value())) {
       if (snapshot.isOutOfStock()) {
           throw new OutOfStockException(...);  // Kịch bản 1: Hết hàng
       }
       throw new InsufficientInventoryException(...);  // Kịch bản 2: Không đủ số lượng
   }
   ```
   - **Rule**: Không được thêm sản phẩm nếu tồn kho không đủ
   - **Kịch bản 1**: Sản phẩm hết hàng (quantity = 0) → `OutOfStockException`
   - **Kịch bản 2**: Số lượng yêu cầu > số lượng tồn kho → `InsufficientInventoryException`

2. **Gộp sản phẩm trùng lặp (Merge Duplicate Items)**:
   ```java
   final CartItem existing = items.get(snapshot.productId());
   if (existing != null) {
       final int nextQuantity = existing.quantity().value() + requestedQuantity.value();
       if (nextQuantity > snapshot.availableQuantity()) {
           throw new InsufficientInventoryException(...);  // Edge case: Tăng số lượng vượt quá tồn kho
       }
       existing.increaseQuantity(requestedQuantity);
       // ...
   }
   ```
   - **Rule**: Nếu sản phẩm đã có trong giỏ, tăng số lượng thay vì tạo dòng mới
   - **Edge case**: Kiểm tra tổng số lượng (số lượng hiện có + số lượng mới) không vượt quá tồn kho

3. **Tạo dòng sản phẩm mới**:
   ```java
   final CartItem newItem = CartItem.create(snapshot.productId(), requestedQuantity, snapshot.unitPrice());
   items.put(snapshot.productId(), newItem);
   ```
   - **Rule**: Nếu sản phẩm chưa có trong giỏ, tạo dòng mới

4. **Domain Events**:
   ```java
   registerEvent(snapshot.productId(), requestedQuantity.value());
   ```
   - **Rule**: Mỗi khi thêm sản phẩm, tạo domain event `CartItemAddedEvent` để các hệ thống khác có thể lắng nghe (ví dụ: analytics, notifications)

#### 1.3. Tính tổng tiền (`total`)
```java
public Money total()
```
- **Nghiệp vụ**: Tính tổng tiền của toàn bộ giỏ hàng
- **Business Rule**: 
  - Tổng tiền = Tổng của (đơn giá × số lượng) của tất cả sản phẩm
  - Sử dụng `Money` value object để đảm bảo tính chính xác (không dùng `double`)

#### 1.4. Tìm sản phẩm (`findItem`)
```java
public Optional<CartItem> findItem(final ProductId productId)
```
- **Nghiệp vụ**: Tìm một sản phẩm trong giỏ hàng theo ProductId
- **Business Rule**: Trả về `Optional` để xử lý trường hợp không tìm thấy

#### 1.5. Domain Events (`pullEvents`)
```java
public List<DomainEvent> pullEvents()
```
- **Nghiệp vụ**: Lấy và xóa tất cả domain events đã được đăng ký
- **Business Rule**: 
  - Events được lấy ra một lần (sau đó bị xóa)
  - Đảm bảo mỗi event chỉ được xử lý một lần

---

## 2. CartItem.java - Entity trong Aggregate

### Vai trò
`CartItem` là **Entity** nằm trong Aggregate `Cart`, đại diện cho một dòng sản phẩm trong giỏ hàng.

### Nghiệp vụ chính

#### 2.1. Tạo CartItem (`create`)
```java
static CartItem create(final ProductId productId, final Quantity quantity, final Money unitPrice)
```
- **Nghiệp vụ**: Tạo một dòng sản phẩm trong giỏ hàng
- **Business Rules**:
  - Mỗi CartItem phải có ProductId, Quantity, và UnitPrice
  - UnitPrice được lưu tại thời điểm thêm vào giỏ (price snapshot) - đảm bảo giá không thay đổi sau khi thêm

#### 2.2. Tính tổng tiền dòng (`lineTotal`)
```java
public Money lineTotal()
```
- **Nghiệp vụ**: Tính tổng tiền của một dòng sản phẩm
- **Business Rule**: 
  - Tổng tiền dòng = Đơn giá × Số lượng
  - Sử dụng `Money.multiply()` để đảm bảo tính chính xác

#### 2.3. Tăng số lượng (`increaseQuantity`)
```java
void increaseQuantity(final Quantity increment)
```
- **Nghiệp vụ**: Tăng số lượng sản phẩm trong dòng
- **Business Rule**: 
  - Số lượng mới = Số lượng hiện có + Số lượng tăng thêm
  - Tạo Quantity mới (immutable) thay vì thay đổi trực tiếp

---

## 3. Value Objects

### 3.1. CartId.java - Định danh giỏ hàng

#### Nghiệp vụ
- **Định danh duy nhất**: Mỗi giỏ hàng có một ID duy nhất
- **Tạo ID mới**: `newId()` - tự động generate UUID
- **Validation**: Kế thừa từ `Identifier` - đảm bảo ID không null/blank

#### Business Rules
- ID phải là string không rỗng
- ID được generate tự động khi tạo giỏ hàng mới

---

### 3.2. Money.java - Giá trị tiền tệ

#### Nghiệp vụ
Đại diện cho giá trị tiền tệ với độ chính xác cao (không dùng `double` để tránh lỗi làm tròn).

#### Business Rules

1. **Độ chính xác**:
   ```java
   this.amount = amount.setScale(2, RoundingMode.HALF_UP);
   ```
   - Luôn làm tròn đến 2 chữ số thập phân
   - Sử dụng `HALF_UP` (làm tròn lên nếu >= 0.5)

2. **Phép toán tiền tệ**:
   - `add(Money other)`: Cộng hai số tiền
   - `multiply(int factor)`: Nhân số tiền với một số nguyên
   - Tất cả phép toán đều tạo đối tượng mới (immutable)

3. **So sánh**:
   - Implement `Comparable<Money>` để so sánh giá trị
   - Sử dụng `BigDecimal.compareTo()` để đảm bảo chính xác

#### Lý do sử dụng
- **Tránh lỗi làm tròn**: `double` có thể gây lỗi làm tròn (ví dụ: 0.1 + 0.2 = 0.30000000000000004)
- **Độ chính xác**: `BigDecimal` đảm bảo tính toán chính xác cho tiền tệ

---

### 3.3. Quantity.java - Số lượng sản phẩm

#### Nghiệp vụ
Đại diện cho số lượng sản phẩm với validation nghiêm ngặt.

#### Business Rules

1. **Validation**:
   ```java
   if (value <= 0) {
       throw new IllegalArgumentException("quantity must be positive");
   }
   ```
   - Số lượng phải > 0 (không được âm hoặc bằng 0)

2. **Phép toán**:
   - `add(Quantity other)`: Cộng hai số lượng
   - Tạo đối tượng mới (immutable)

3. **So sánh**:
   - Implement `Comparable<Quantity>` để so sánh số lượng

---

### 3.4. InventorySnapshot.java - Snapshot tồn kho

#### Nghiệp vụ
Đại diện cho **snapshot** (ảnh chụp) thông tin tồn kho tại một thời điểm cụ thể.

#### Business Rules

1. **Validation**:
   ```java
   if (availableQuantity < 0) {
       throw new IllegalArgumentException("availableQuantity cannot be negative");
   }
   ```
   - Số lượng tồn kho không được âm (có thể = 0 nếu hết hàng)

2. **Business Logic Methods**:

   a. **Kiểm tra hết hàng**:
   ```java
   public boolean isOutOfStock() {
       return availableQuantity <= 0;
   }
   ```
   - **Rule**: Sản phẩm hết hàng nếu số lượng <= 0

   b. **Kiểm tra đủ số lượng**:
   ```java
   public boolean canFulfill(final int requestedQuantity) {
       return availableQuantity >= requestedQuantity;
   }
   ```
   - **Rule**: Có thể đáp ứng yêu cầu nếu số lượng tồn kho >= số lượng yêu cầu

3. **Price Snapshot**:
   - `unitPrice` được lưu tại thời điểm snapshot
   - **Rule**: Giá được "đóng băng" tại thời điểm thêm vào giỏ, không thay đổi sau đó

4. **Product Name**:
   - Lưu tên sản phẩm để hiển thị (không cần query lại từ Product service)

#### Tại sao là "Snapshot"?
- Tồn kho có thể thay đổi theo thời gian
- Snapshot đảm bảo logic kiểm tra tồn kho dựa trên dữ liệu tại thời điểm thêm vào giỏ
- Tránh race condition khi nhiều người dùng cùng thêm sản phẩm

---

## Tổng kết Business Rules

### Rules được enforce trong Cart.addItem():

1. ✅ **Không thêm sản phẩm hết hàng** (quantity = 0)
2. ✅ **Không thêm nếu số lượng yêu cầu > tồn kho**
3. ✅ **Gộp sản phẩm trùng lặp** (tăng số lượng thay vì tạo dòng mới)
4. ✅ **Kiểm tra tổng số lượng khi tăng** (không vượt quá tồn kho)
5. ✅ **Tạo domain event** mỗi khi thêm sản phẩm
6. ✅ **Price snapshot** - giá không thay đổi sau khi thêm vào giỏ

### Rules được enforce trong Value Objects:

1. ✅ **Money**: Độ chính xác 2 chữ số thập phân, immutable
2. ✅ **Quantity**: Phải > 0, immutable
3. ✅ **InventorySnapshot**: Số lượng tồn kho >= 0
4. ✅ **CartId**: Không null/blank, tự động generate UUID

---

## Design Patterns được sử dụng

1. **Aggregate Pattern**: `Cart` là Aggregate Root, quản lý `CartItem`
2. **Value Object Pattern**: `Money`, `Quantity`, `InventorySnapshot` là immutable
3. **Domain Events Pattern**: `CartItemAddedEvent` để thông báo các hệ thống khác
4. **Snapshot Pattern**: `InventorySnapshot` lưu trữ trạng thái tại một thời điểm

---

**Tài liệu này giải thích toàn bộ business logic trong domain cart, giúp developers hiểu rõ các quy tắc nghiệp vụ được enforce trong code.**


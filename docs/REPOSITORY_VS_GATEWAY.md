# Repository vs Gateway - Sự khác biệt

## Câu hỏi

Tại sao cùng là lưu vào bộ nhớ (in-memory) nhưng lại có 2 tên khác nhau: **Repository** và **Gateway**?

## Trả lời ngắn gọn

- **Repository**: Quản lý dữ liệu **của chính domain** (Cart - thuộc về ứng dụng của bạn)
- **Gateway**: Truy cập dữ liệu **từ hệ thống bên ngoài** (Inventory - có thể là service khác, API khác, hoặc database riêng)

---

## So sánh chi tiết

### 1. Repository (CartRepository)

```java
public interface CartRepository {
    Optional<Cart> findById(CartId cartId);
    Optional<Cart> findByUserId(UserId userId);
    Cart save(Cart cart);  // ← Có thể CREATE, UPDATE, DELETE
}
```

**Đặc điểm:**
- ✅ Quản lý **Aggregate Root** của domain (Cart là entity chính)
- ✅ Có quyền **CREATE, UPDATE, DELETE** (full CRUD)
- ✅ Dữ liệu **thuộc về ứng dụng** của bạn
- ✅ Có thể **thay đổi trạng thái** của entity
- ✅ Trong tương lai: Có thể migrate sang database của chính bạn

**Ví dụ thực tế:**
- Cart là dữ liệu do ứng dụng của bạn tạo ra và quản lý
- User thêm sản phẩm vào giỏ → Cart được tạo/cập nhật
- Bạn có toàn quyền kiểm soát Cart

---

### 2. Gateway (InventoryGateway)

```java
public interface InventoryGateway {
    Optional<InventorySnapshot> fetch(ProductId productId);  // ← Chỉ READ
}
```

**Đặc điểm:**
- ✅ Truy cập dữ liệu **từ hệ thống bên ngoài**
- ✅ Chỉ **READ** (fetch) - không có CREATE/UPDATE/DELETE
- ✅ Dữ liệu **không thuộc về ứng dụng** của bạn
- ✅ **Không thể thay đổi** trạng thái (chỉ đọc snapshot)
- ✅ Trong tương lai: Có thể là REST API, gRPC, hoặc database khác

**Ví dụ thực tế:**
- Inventory có thể là:
  - Service riêng (Inventory Service)
  - Database riêng (Product Database)
  - API của bên thứ 3
  - Microservice khác
- Bạn chỉ **đọc** thông tin, không có quyền thay đổi
- Dữ liệu được quản lý bởi hệ thống khác

---

## Sơ đồ minh họa

```
┌─────────────────────────────────────────┐
│   Your Application (Cart Domain)      │
│                                         │
│   ┌──────────────────────┐            │
│   │ CartRepository        │            │
│   │ - save(Cart)          │ ← Quản lý  │
│   │ - findById()          │   dữ liệu  │
│   │ - findByUserId()      │   của bạn  │
│   └──────────────────────┘            │
│              │                          │
│              ▼                          │
│   ┌──────────────────────┐            │
│   │ Your Database        │            │
│   │ (MySQL/PostgreSQL)   │            │
│   └──────────────────────┘            │
└─────────────────────────────────────────┘

┌─────────────────────────────────────────┐
│   External System                       │
│   (Inventory Service / Product DB)      │
│                                         │
│   ┌──────────────────────┐            │
│   │ InventoryGateway     │            │
│   │ - fetch(productId)   │ ← Chỉ đọc  │
│   └──────────────────────┘   từ hệ   │
│              │                thống    │
│              ▼                khác     │
│   ┌──────────────────────┐            │
│   │ External Database    │            │
│   │ (Không phải của bạn) │            │
│   └──────────────────────┘            │
└─────────────────────────────────────────┘
```

---

## Tại sao cùng là InMemory nhưng tên khác nhau?

### Trường hợp hiện tại (Development/Testing)

Cả 2 đều dùng `ConcurrentHashMap` để lưu trong bộ nhớ:

```java
// Repository
public class InMemoryCartRepository {
    private final Map<String, Cart> carts = new ConcurrentHashMap<>();
    // ...
}

// Gateway
public class InMemoryInventoryGateway {
    private final Map<String, InventorySnapshot> inventory = new ConcurrentHashMap<>();
    // ...
}
```

**Nhưng ý nghĩa khác nhau:**

1. **InMemoryCartRepository**:
   - Trong production: Sẽ là `MySqlCartRepository` → lưu vào **database của bạn**
   - Dữ liệu Cart **thuộc về bạn**, bạn quản lý

2. **InMemoryInventoryGateway**:
   - Trong production: Có thể là:
     - `RestInventoryGateway` → gọi REST API của Inventory Service
     - `GrpcInventoryGateway` → gọi gRPC của Product Service
     - `MySqlInventoryGateway` → đọc từ database khác (nếu inventory ở database riêng)
   - Dữ liệu Inventory **không thuộc về bạn**, bạn chỉ đọc

---

## Ví dụ thực tế

### Scenario: E-commerce System

**Repository (Cart):**
```
User thêm sản phẩm vào giỏ hàng
  ↓
CartRepository.save(cart)  ← Bạn tạo/cập nhật Cart
  ↓
Lưu vào database của bạn
  ↓
Cart thuộc về ứng dụng của bạn
```

**Gateway (Inventory):**
```
Cần kiểm tra số lượng tồn kho
  ↓
InventoryGateway.fetch(productId)  ← Bạn chỉ đọc
  ↓
Gọi API của Inventory Service (hệ thống khác)
  ↓
Inventory được quản lý bởi hệ thống khác
```

---

## Khi nào dùng Repository? Khi nào dùng Gateway?

### Dùng Repository khi:
- ✅ Quản lý **Aggregate Root** của domain
- ✅ Dữ liệu **thuộc về ứng dụng** của bạn
- ✅ Cần **CREATE, UPDATE, DELETE**
- ✅ Có quyền **kiểm soát** dữ liệu

**Ví dụ:**
- `CartRepository` - quản lý giỏ hàng
- `OrderRepository` - quản lý đơn hàng
- `UserRepository` - quản lý người dùng

### Dùng Gateway khi:
- ✅ Truy cập dữ liệu **từ hệ thống bên ngoài**
- ✅ Dữ liệu **không thuộc về ứng dụng** của bạn
- ✅ Chủ yếu **READ** (fetch, get)
- ✅ **Không có quyền** thay đổi dữ liệu

**Ví dụ:**
- `InventoryGateway` - đọc tồn kho từ service khác
- `PaymentGateway` - gọi payment service
- `ShippingGateway` - gọi shipping service
- `EmailGateway` - gửi email qua service bên ngoài

---

## Trong code của bạn

### CartRepository
```java
// Quản lý Cart - entity của domain
Cart cart = cartRepository.findByUserId(userId)
    .orElseGet(() -> Cart.create(userId));  // ← Có thể tạo mới

cart.addItem(snapshot, quantity);  // ← Thay đổi Cart
cartRepository.save(cart);  // ← Lưu thay đổi
```

**Trách nhiệm:**
- Quản lý lifecycle của Cart
- Persist Cart vào storage
- Cart là aggregate root của domain

### InventoryGateway
```java
// Chỉ đọc Inventory - từ hệ thống khác
Optional<InventorySnapshot> snapshot = inventoryGateway.fetch(productId);
// ← Chỉ READ, không thể CREATE/UPDATE/DELETE
```

**Trách nhiệm:**
- Chỉ đọc thông tin từ external system
- Trả về snapshot (bản sao, không phải entity)
- Không có quyền thay đổi inventory

---

## Tóm tắt

| Tiêu chí | Repository | Gateway |
|----------|-----------|---------|
| **Dữ liệu** | Thuộc về domain của bạn | Từ hệ thống bên ngoài |
| **Quyền** | CREATE, READ, UPDATE, DELETE | Chủ yếu READ |
| **Kiểm soát** | Có toàn quyền | Chỉ đọc |
| **Ví dụ** | Cart, Order, User | Inventory, Payment, Shipping |
| **Production** | Database của bạn | API/Service khác |

---

## Kết luận

Mặc dù cả 2 đều dùng `ConcurrentHashMap` trong development, nhưng:

- **Repository** = Quản lý dữ liệu **của bạn**
- **Gateway** = Đọc dữ liệu **từ hệ thống khác**

Tên gọi phản ánh **trách nhiệm và ý nghĩa**, không phải cách implement. Trong production, chúng sẽ khác nhau hoàn toàn!


# API Examples - Add to Cart

## Request (Client → Server)

### Endpoint

```
POST /api/carts/items
```

### Headers

```
X-User-Id: user-123
Content-Type: application/json
```

### Request Body (Simplified - theo pattern Fahasa)

```json
{
  "productId": "SKU-1",
  "quantity": 2
}
```

**Notes:**

- Client **KHÔNG** gửi `userId` hoặc `cartId`
- `userId` được lấy từ authentication (JWT/Session) qua header `X-User-Id`
- Backend tự động tạo cart nếu user chưa có

---

## Response (Server → Client)

### Success Response (HTTP 200)

```json
{
  "success": true,
  "message": "Đã thêm vào giỏ hàng",
  "cart": {
    "cartId": "cart-abc-123",
    "itemCount": 3,
    "total": 250000
  },
  "items": [
    {
      "productId": "SKU-1",
      "quantity": 2,
      "unitPrice": 50000,
      "lineTotal": 100000
    },
    {
      "productId": "SKU-2",
      "quantity": 1,
      "unitPrice": 150000,
      "lineTotal": 150000
    }
  ]
}
```

### Error Response (HTTP 400)

```json
{
  "success": false,
  "message": "Sản phẩm không đủ hàng"
}
```

---

## Comparison với Fahasa

### Request

| Aspect | Fahasa                | Dự án của bạn           | Đánh giá           |
| ------ | --------------------- | ----------------------- | ------------------ |
| Fields | 2 (product_id, qty)   | 2 (productId, quantity) | ✅ Tương đương     |
| userId | Không có (từ session) | Không có (từ header)    | ✅ Giống nhau      |
| Naming | Snake_case            | CamelCase               | ⚠️ Convention khác |

### Response

| Aspect           | Fahasa                                 | Dự án của bạn | Cải tiến tiếp |
| ---------------- | -------------------------------------- | ------------- | ------------- |
| Success flag     | ✅ Có                                  | ✅ Có         | ✅            |
| Cart summary     | ✅ Có                                  | ✅ Có         | ✅            |
| Product info     | ✅ Full (name, image, price, discount) | ⚠️ Chỉ có ID  | 🔧 Cần enrich |
| Inventory status | ✅ `out_of_stock`                      | ❌ Không có   | 🔧 Cần thêm   |
| Discount info    | ✅ Có                                  | ❌ Không có   | 🔧 Cần thêm   |

---

## Cải tiến tiếp theo

### 1. Enrich Product Info

Response hiện tại chỉ có `productId`. Nên thêm:

```json
{
  "productId": "SKU-1",
  "productName": "Laptop Dell XPS 13",
  "image": "https://cdn.example.com/laptop.jpg",
  "quantity": 2,
  "unitPrice": 50000,
  "originalPrice": 55000,
  "discount": 5000,
  "discountPercent": 9,
  "lineTotal": 100000
}
```

### 2. Add Inventory Status

```json
{
  "cart": { ... },
  "inventory": {
    "SKU-1": {
      "available": 10,
      "outOfStock": false
    }
  }
}
```

### 3. Add Cart Totals

```json
{
  "cart": {
    "subtotal": 250000,
    "discount": 20000,
    "tax": 12500,
    "total": 242500
  }
}
```

---

## Ưu điểm của Implementation hiện tại

✅ **Security**: Client không gửi userId, backend inject từ auth  
✅ **Simplicity**: Request chỉ 2 fields, dễ sử dụng  
✅ **Auto-create**: Tự động tạo cart cho user mới  
✅ **Error handling**: Clear error messages  
✅ **REST conventions**: Đúng HTTP status codes

---

## Testing với cURL

```bash
# Add item to cart
curl -X POST http://localhost:8080/api/carts/items \
  -H "Content-Type: application/json" \
  -H "X-User-Id: user-123" \
  -d '{
    "productId": "SKU-1",
    "quantity": 2
  }'
```

---

## So sánh Architecture

### Fahasa (Production)

```
Client → API Gateway → Cart Service → [Product Service, Inventory Service, Pricing Service]
                                    ↓
                              [Cache Layer (Redis)]
                                    ↓
                              [Database (MySQL)]
```

### Dự án của bạn (Learning)

```
Client → Controller → Service → Domain → Repository
                         ↓
                   InventoryGateway
```

**Điểm khác biệt:**

- Fahasa: Microservices, cần enrich data từ nhiều services
- Bạn: Monolith, data đơn giản hơn
- Fahasa: Cache layer cho performance
- Bạn: In-memory repository (demo)

---

**Kết luận**: Implementation hiện tại đã **đơn giản hóa** và **bảo mật** tốt theo pattern Fahasa.
Các cải tiến về product enrichment và discount có thể thêm sau khi có ProductService.

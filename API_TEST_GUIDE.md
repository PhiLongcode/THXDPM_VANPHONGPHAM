# API Testing Guide - Add to Cart

## 🚀 Quick Start

### 1. Start the Application

```bash
# Using Maven Wrapper (Windows)
.\mvnw.cmd spring-boot:run

# Or using Maven Wrapper (Linux/Mac)
./mvnw spring-boot:run

# Or if you have Maven installed
mvn spring-boot:run
```

Application will start on: **http://localhost:8080**

---

## 📝 API Endpoints

### Add Item to Cart

**Endpoint:** `POST     `

**Headers:**

```
Content-Type: application/json
X-User-Id: user123
```

**Request Body:**

```json
{
  "productId": "SKU-1",
  "quantity": "2"
}
```

---

## 🧪 Test Cases

### Test Case 1: Add Item Successfully ✅

**Request:**

```bash
curl -X POST http://localhost:8080/api/carts/add-item \
  -H "Content-Type: application/json" \
  -H "X-User-Id: user123" \
  -d "{\"productId\":\"SKU-1\",\"quantity\":\"2\"}"
```

**Expected Response (200 OK):**

```json
{
  "success": true,
  "message": "Đã thêm vào giỏ hàng",
  "cart": {
    "cartId": "cart-uuid-here",
    "itemCount": 1,
    "total": "110.00"
  },
  "items": [
    {
      "productId": "SKU-1",
      "quantity": 2,
      "unitPrice": "50.00",
      "lineSubtotal": "100.00",
      "lineTax": "10.00",
      "lineTotal": "110.00"
    }
  ]
}
```

**Explanation:**

- Product SKU-1 has price $50.00 with 10% tax
- Quantity: 2
- Subtotal: $50 × 2 = $100
- Tax: $100 × 10% = $10
- Total: $110

---

### Test Case 2: Add Same Item Again (Update Quantity) ✅

**Request:**

```bash
curl -X POST http://localhost:8080/api/carts/add-item \
  -H "Content-Type: application/json" \
  -H "X-User-Id: user123" \
  -d "{\"productId\":\"SKU-1\",\"quantity\":\"1\"}"
```

**Expected Response (200 OK):**

```json
{
  "success": true,
  "message": "Đã thêm vào giỏ hàng",
  "cart": {
    "cartId": "cart-uuid-here",
    "itemCount": 1,
    "total": "165.00"
  },
  "items": [
    {
      "productId": "SKU-1",
      "quantity": 3,
      "unitPrice": "50.00",
      "lineSubtotal": "150.00",
      "lineTax": "15.00",
      "lineTotal": "165.00"
    }
  ]
}
```

**Explanation:**

- Previous quantity: 2
- Added quantity: 1
- New quantity: 3
- Total: $50 × 3 + 10% tax = $165

---

### Test Case 3: Out of Stock ❌

**Request:**

```bash
curl -X POST http://localhost:8080/api/carts/add-item \
  -H "Content-Type: application/json" \
  -H "X-User-Id: user123" \
  -d "{\"productId\":\"SKU-2\",\"quantity\":\"1\"}"
```

**Expected Response (400 Bad Request):**

```json
{
  "success": false,
  "message": "Sản phẩm SKU-2 đã hết hàng"
}
```

**Explanation:**

- SKU-2 has 0 available quantity
- Domain throws `OutOfStockException`

---

### Test Case 4: Insufficient Inventory ❌

**Request:**

```bash
curl -X POST http://localhost:8080/api/carts/add-item \
  -H "Content-Type: application/json" \
  -H "X-User-Id: user123" \
  -d "{\"productId\":\"SKU-1\",\"quantity\":\"100\"}"
```

**Expected Response (400 Bad Request):**

```json
{
  "success": false,
  "message": "Sản phẩm SKU-1 chỉ còn 5 sản phẩm"
}
```

**Explanation:**

- SKU-1 only has 5 units available
- Requested 100 units
- Domain throws `InsufficientInventoryException`

---

### Test Case 5: Invalid Quantity (Negative) ❌

**Request:**

```bash
curl -X POST http://localhost:8080/api/carts/add-item \
  -H "Content-Type: application/json" \
  -H "X-User-Id: user123" \
  -d "{\"productId\":\"SKU-1\",\"quantity\":\"-1\"}"
```

**Expected Response (400 Bad Request):**

```json
{
  "success": false,
  "message": "Số lượng phải lớn hơn 0"
}
```

**Explanation:**

- Quantity Value Object validates value > 0
- Throws `IllegalArgumentException`
- Service catches and returns Result.fail()

---

### Test Case 6: Invalid Quantity (Zero) ❌

**Request:**

```bash
curl -X POST http://localhost:8080/api/carts/add-item \
  -H "Content-Type: application/json" \
  -H "X-User-Id: user123" \
  -d "{\"productId\":\"SKU-1\",\"quantity\":\"0\"}"
```

**Expected Response (400 Bad Request):**

```json
{
  "success": false,
  "message": "Số lượng phải lớn hơn 0"
}
```

---

### Test Case 7: Product Not Found ❌

**Request:**

```bash
curl -X POST http://localhost:8080/api/carts/add-item \
  -H "Content-Type: application/json" \
  -H "X-User-Id: user123" \
  -d "{\"productId\":\"SKU-999\",\"quantity\":\"1\"}"
```

**Expected Response (400 Bad Request):**

```json
{
  "success": false,
  "message": "Sản phẩm không tồn tại trong hệ thống"
}
```

**Explanation:**

- SKU-999 does not exist in inventory
- InventoryGateway returns Optional.empty()

---

### Test Case 8: Different User, Different Cart ✅

**Request:**

```bash
curl -X POST http://localhost:8080/api/carts/add-item \
  -H "Content-Type: application/json" \
  -H "X-User-Id: user456" \
  -d "{\"productId\":\"SKU-1\",\"quantity\":\"1\"}"
```

**Expected Response (200 OK):**

```json
{
  "success": true,
  "message": "Đã thêm vào giỏ hàng",
  "cart": {
    "cartId": "different-cart-uuid",
    "itemCount": 1,
    "total": "55.00"
  },
  "items": [
    {
      "productId": "SKU-1",
      "quantity": 1,
      "unitPrice": "50.00",
      "lineSubtotal": "50.00",
      "lineTax": "5.00",
      "lineTotal": "55.00"
    }
  ]
}
```

**Explanation:**

- Different user (user456) gets a separate cart
- Cart is isolated per user

---

## 🧰 Testing Tools

### Option 1: cURL (Command Line)

Already shown in examples above. Best for quick testing and CI/CD.

### Option 2: PowerShell (Windows)

```powershell
# Test Case 1: Add item successfully
Invoke-RestMethod -Uri "http://localhost:8080/api/carts/add-item" `
  -Method POST `
  -Headers @{"Content-Type"="application/json"; "X-User-Id"="user123"} `
  -Body '{"productId":"SKU-1","quantity":"2"}'

# Test Case 3: Out of stock
Invoke-RestMethod -Uri "http://localhost:8080/api/carts/add-item" `
  -Method POST `
  -Headers @{"Content-Type"="application/json"; "X-User-Id"="user123"} `
  -Body '{"productId":"SKU-2","quantity":"1"}'
```

### Option 3: Postman

1. **Create New Request**

   - Method: `POST`
   - URL: `http://localhost:8080/api/carts/add-item`

2. **Headers Tab:**

   ```
   Content-Type: application/json
   X-User-Id: user123
   ```

3. **Body Tab (raw JSON):**

   ```json
   {
     "productId": "SKU-1",
     "quantity": "2"
   }
   ```

4. **Click Send**

### Option 4: REST Client (VS Code Extension)

Create a file `test.http`:

```http
### Test Case 1: Add item successfully
POST http://localhost:8080/api/carts/add-item
Content-Type: application/json
X-User-Id: user123

{
  "productId": "SKU-1",
  "quantity": "2"
}

### Test Case 2: Add same item again
POST http://localhost:8080/api/carts/add-item
Content-Type: application/json
X-User-Id: user123

{
  "productId": "SKU-1",
  "quantity": "1"
}

### Test Case 3: Out of stock
POST http://localhost:8080/api/carts/add-item
Content-Type: application/json
X-User-Id: user123

{
  "productId": "SKU-2",
  "quantity": "1"
}

### Test Case 4: Insufficient inventory
POST http://localhost:8080/api/carts/add-item
Content-Type: application/json
X-User-Id: user123

{
  "productId": "SKU-1",
  "quantity": "100"
}

### Test Case 5: Invalid quantity (negative)
POST http://localhost:8080/api/carts/add-item
Content-Type: application/json
X-User-Id: user123

{
  "productId": "SKU-1",
  "quantity": "-1"
}

### Test Case 6: Product not found
POST http://localhost:8080/api/carts/add-item
Content-Type: application/json
X-User-Id: user123

{
  "productId": "SKU-999",
  "quantity": "1"
}
```

Click "Send Request" above each `###` comment.

---

## 📊 Test Data

### Available Products (In-Memory)

| Product ID | Available Quantity | Unit Price | Tax Rate |
| ---------- | ------------------ | ---------- | -------- |
| SKU-1      | 5                  | $50.00     | 10%      |
| SKU-2      | 0                  | $15.00     | 10%      |

**Note:** Data is stored in `InMemoryInventoryGateway` for testing purposes.

---

## 🔍 Verify Results

### Check Application Logs

Watch the console output for:

```
Business rule validation: Inventory check
Cart item added: productId=SKU-1, quantity=2
Domain event: CartItemAddedEvent
```

### Expected Behavior

1. **First Request:** Creates new cart for user
2. **Second Request (same user):** Updates existing cart
3. **Invalid Data:** Returns 400 with error message
4. **Business Rule Violation:** Returns 400 with specific error

---

## 🧪 Automated Testing

Run unit tests to verify business logic:

```bash
# Run all tests
.\mvnw.cmd test

# Run specific test
.\mvnw.cmd test -Dtest=AddItemToCartServiceTest

# Run cart domain tests
.\mvnw.cmd test -Dtest=CartTest
```

### Key Test Files:

- `AddItemToCartServiceTest.java` - Use case tests
- `CartTest.java` - Domain logic tests
- `InMemoryCartRepositoryTest.java` - Repository tests

---

## 🐛 Troubleshooting

### Issue 1: Application won't start

**Solution:**

```bash
# Clean and rebuild
.\mvnw.cmd clean install
.\mvnw.cmd spring-boot:run
```

### Issue 2: Port 8080 already in use

**Solution:**

```bash
# Find process using port 8080
netstat -ano | findstr :8080

# Kill the process (replace PID)
taskkill /PID <PID> /F

# Or change port in application.properties
server.port=8081
```

### Issue 3: 404 Not Found

**Check:**

- URL is correct: `/api/carts/add-item` (not `/api/carts/items`)
- Application is running
- No errors in console

### Issue 4: 400 Bad Request with no message

**Check:**

- Request body is valid JSON
- Content-Type header is set
- ProductId and quantity are strings

---

## 📈 Test Sequence Example

**Complete Flow:**

```bash
# 1. Start fresh - add 2 items of SKU-1
curl -X POST http://localhost:8080/api/carts/add-item \
  -H "Content-Type: application/json" \
  -H "X-User-Id: testuser" \
  -d "{\"productId\":\"SKU-1\",\"quantity\":\"2\"}"
# Expected: total = $110.00, quantity = 2

# 2. Add 1 more SKU-1 (should update to 3)
curl -X POST http://localhost:8080/api/carts/add-item \
  -H "Content-Type: application/json" \
  -H "X-User-Id: testuser" \
  -d "{\"productId\":\"SKU-1\",\"quantity\":\"1\"}"
# Expected: total = $165.00, quantity = 3

# 3. Try to add out of stock item
curl -X POST http://localhost:8080/api/carts/add-item \
  -H "Content-Type: application/json" \
  -H "X-User-Id: testuser" \
  -d "{\"productId\":\"SKU-2\",\"quantity\":\"1\"}"
# Expected: 400 Bad Request - out of stock

# 4. Try to exceed inventory (only 5 available, already have 3)
curl -X POST http://localhost:8080/api/carts/add-item \
  -H "Content-Type: application/json" \
  -H "X-User-Id: testuser" \
  -d "{\"productId\":\"SKU-1\",\"quantity\":\"3\"}"
# Expected: 400 Bad Request - insufficient inventory
# (3 existing + 3 new = 6, but only 5 available)
```

---

## ✅ Success Criteria

A successful test should show:

1. ✅ **200 OK** for valid requests
2. ✅ **Cart ID** is returned and consistent for same user
3. ✅ **Item count** and **total** are correct
4. ✅ **Tax calculation** is accurate (10% VAT)
5. ✅ **Quantity update** works for existing items
6. ✅ **400 Bad Request** for:
   - Out of stock products
   - Insufficient inventory
   - Invalid quantity (negative, zero)
   - Non-existent products
7. ✅ **Separate carts** for different users

---

## 📚 Additional Resources

- **API Documentation:** `API_EXAMPLES.md`
- **Business Logic:** `CART_DOMAIN_BUSINESS_LOGIC.md`
- **Use Case Details:** `USE_CASE_ADD_TO_CART.md`
- **Architecture:** `ADD_TO_CART_SEQUENCE_ASCII.txt`

---

**Generated:** 2025-11-26  
**Version:** 1.0  
**Application:** GK_TKXDPM E-commerce System

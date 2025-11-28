# Hướng dẫn tích hợp MySQL vào Clean Architecture

## Tổng quan

Hiện tại project đang sử dụng **InMemory** implementations cho Repository và Gateway. Để chuyển sang **MySQL**, bạn chỉ cần:

1. Thêm dependencies vào `pom.xml`
2. Cấu hình database trong `application.properties`
3. Tạo MySQL implementations mới
4. Cập nhật `ApplicationConfig` để inject MySQL implementations

**Quan trọng**: Không cần thay đổi code ở Application layer hay Domain layer. Chỉ thay đổi Infrastructure layer.

---

## Bước 1: Thêm Dependencies vào pom.xml

Thêm vào `pom.xml` trong thẻ `<dependencies>`:

```xml
<!-- Spring Data JPA -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>

<!-- MySQL Connector -->
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
```

---

## Bước 2: Cấu hình Database trong application.properties

Thêm vào `src/main/resources/application.properties`:

```properties
# MySQL Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/gk_tkxdpm?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=your_password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
spring.jpa.properties.hibernate.format_sql=true
```

---

## Bước 3: Tạo JPA Entities (Infrastructure Layer)

Tạo các JPA Entity classes trong `infrastructure/persistence/entity/`:

### CartEntity.java
```java
package com.giadinh.gk_tkxdpm.infrastructure.persistence.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "carts")
public class CartEntity {
    @Id
    private String id;
    
    @Column(nullable = false)
    private String userId;
    
    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CartItemEntity> items = new ArrayList<>();
    
    // Constructors, getters, setters
}
```

### CartItemEntity.java
```java
package com.giadinh.gk_tkxdpm.infrastructure.persistence.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "cart_items")
public class CartItemEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "cart_id")
    private CartEntity cart;
    
    @Column(nullable = false)
    private String productId;
    
    @Column(nullable = false)
    private Integer quantity;
    
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal unitPrice;
    
    // Constructors, getters, setters
}
```

### InventoryEntity.java
```java
package com.giadinh.gk_tkxdpm.infrastructure.persistence.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "inventory")
public class InventoryEntity {
    @Id
    private String productId;
    
    @Column(nullable = false)
    private Integer availableQuantity;
    
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal unitPrice;
    
    private String productName;
    
    // Constructors, getters, setters
}
```

---

## Bước 4: Tạo JPA Repositories (Spring Data JPA)

Tạo trong `infrastructure/persistence/repository/`:

### CartJpaRepository.java
```java
package com.giadinh.gk_tkxdpm.infrastructure.persistence.repository;

import com.giadinh.gk_tkxdpm.infrastructure.persistence.entity.CartEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CartJpaRepository extends JpaRepository<CartEntity, String> {
    Optional<CartEntity> findByUserId(String userId);
}
```

### InventoryJpaRepository.java
```java
package com.giadinh.gk_tkxdpm.infrastructure.persistence.repository;

import com.giadinh.gk_tkxdpm.infrastructure.persistence.entity.InventoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryJpaRepository extends JpaRepository<InventoryEntity, String> {
}
```

---

## Bước 5: Tạo MySQL Implementations

### MySqlCartRepository.java
```java
package com.giadinh.gk_tkxdpm.infrastructure.repository;

import com.giadinh.gk_tkxdpm.application.port.output.CartRepository;
import com.giadinh.gk_tkxdpm.domain.entity.cart.Cart;
import com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject.CartId;
import com.giadinh.gk_tkxdpm.domain.entity.user.valueobject.UserId;
import com.giadinh.gk_tkxdpm.infrastructure.persistence.entity.CartEntity;
import com.giadinh.gk_tkxdpm.infrastructure.persistence.repository.CartJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class MySqlCartRepository implements CartRepository {
    private final CartJpaRepository jpaRepository;
    private final CartMapper mapper; // Mapper để convert giữa Entity và Domain

    public MySqlCartRepository(CartJpaRepository jpaRepository, CartMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<Cart> findById(CartId cartId) {
        return jpaRepository.findById(cartId.value())
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Cart> findByUserId(UserId userId) {
        return jpaRepository.findByUserId(userId.value())
                .map(mapper::toDomain);
    }

    @Override
    public Cart save(Cart cart) {
        CartEntity entity = mapper.toEntity(cart);
        CartEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }
}
```

### MySqlInventoryGateway.java
```java
package com.giadinh.gk_tkxdpm.infrastructure.gateway;

import com.giadinh.gk_tkxdpm.application.port.output.InventoryGateway;
import com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject.InventorySnapshot;
import com.giadinh.gk_tkxdpm.domain.entity.product.valueobject.ProductId;
import com.giadinh.gk_tkxdpm.infrastructure.persistence.entity.InventoryEntity;
import com.giadinh.gk_tkxdpm.infrastructure.persistence.repository.InventoryJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class MySqlInventoryGateway implements InventoryGateway {
    private final InventoryJpaRepository jpaRepository;
    private final InventoryMapper mapper;

    public MySqlInventoryGateway(InventoryJpaRepository jpaRepository, InventoryMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<InventorySnapshot> fetch(ProductId productId) {
        return jpaRepository.findById(productId.value())
                .map(mapper::toDomain);
    }
}
```

---

## Bước 6: Tạo Mappers (Entity ↔ Domain)

### CartMapper.java
```java
package com.giadinh.gk_tkxdpm.infrastructure.repository;

import com.giadinh.gk_tkxdpm.domain.entity.cart.Cart;
import com.giadinh.gk_tkxdpm.infrastructure.persistence.entity.CartEntity;
import org.springframework.stereotype.Component;

@Component
public class CartMapper {
    public CartEntity toEntity(Cart cart) {
        // Convert Domain Cart → JPA CartEntity
        CartEntity entity = new CartEntity();
        entity.setId(cart.id().value());
        entity.setUserId(cart.userId().value());
        // Map items...
        return entity;
    }

    public Cart toDomain(CartEntity entity) {
        // Convert JPA CartEntity → Domain Cart
        // Reconstruct Cart from entity
        return Cart.from(entity); // Hoặc factory method
    }
}
```

---

## Bước 7: Cập nhật ApplicationConfig

Thay đổi `ApplicationConfig.java` để sử dụng MySQL implementations:

```java
@Configuration
public class ApplicationConfig {

    // Comment out hoặc xóa InMemory implementations
    // @Bean
    // public CartRepository cartRepository() {
    //     return new InMemoryCartRepository();
    // }

    // Spring sẽ tự động inject MySqlCartRepository vì có @Repository
    // Nếu muốn explicit:
    
    @Bean
    @Primary // Đánh dấu là implementation chính
    public CartRepository cartRepository(MySqlCartRepository mySqlCartRepository) {
        return mySqlCartRepository;
    }

    @Bean
    @Primary
    public InventoryGateway inventoryGateway(MySqlInventoryGateway mySqlInventoryGateway) {
        return mySqlInventoryGateway;
    }

    // Use Cases giữ nguyên
    @Bean
    public AddItemToCartUseCase addItemToCartUseCase(
        final CartRepository cartRepository,
        final InventoryGateway inventoryGateway
    ) {
        return new AddItemToCartService(cartRepository, inventoryGateway);
    }
}
```

---

## Bước 8: Tạo Database Schema (SQL)

Tạo file `src/main/resources/schema.sql` (optional, nếu không dùng `ddl-auto=update`):

```sql
CREATE DATABASE IF NOT EXISTS gk_tkxdpm;

USE gk_tkxdpm;

CREATE TABLE IF NOT EXISTS carts (
    id VARCHAR(255) PRIMARY KEY,
    user_id VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id)
);

CREATE TABLE IF NOT EXISTS cart_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cart_id VARCHAR(255) NOT NULL,
    product_id VARCHAR(255) NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(19, 2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (cart_id) REFERENCES carts(id) ON DELETE CASCADE,
    INDEX idx_cart_id (cart_id),
    INDEX idx_product_id (product_id)
);

CREATE TABLE IF NOT EXISTS inventory (
    product_id VARCHAR(255) PRIMARY KEY,
    available_quantity INT NOT NULL,
    unit_price DECIMAL(19, 2) NOT NULL,
    product_name VARCHAR(255),
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

---

## Kiến trúc sau khi tích hợp MySQL

```
┌─────────────────────────────────────┐
│   Application Layer                 │
│   - AddItemToCartService            │
│   - CartRepository (interface)     │
│   - InventoryGateway (interface)    │
└──────────────┬──────────────────────┘
               │ depends on
┌──────────────▼──────────────────────┐
│   Infrastructure Layer              │
│   ┌──────────────────────────────┐  │
│   │ MySqlCartRepository          │  │
│   │ implements CartRepository    │  │
│   └──────────┬───────────────────┘  │
│              │ uses                 │
│   ┌──────────▼───────────────────┐  │
│   │ CartJpaRepository            │  │
│   │ (Spring Data JPA)            │  │
│   └──────────┬───────────────────┘  │
│              │ uses                 │
│   ┌──────────▼───────────────────┐  │
│   │ CartEntity (JPA Entity)     │  │
│   │ MySQL Database               │  │
│   └──────────────────────────────┘  │
└─────────────────────────────────────┘
```

---

## Lợi ích của Clean Architecture

✅ **Application Layer không thay đổi**: `AddItemToCartService` vẫn giữ nguyên  
✅ **Domain Layer không thay đổi**: `Cart`, `CartItem` vẫn giữ nguyên  
✅ **Chỉ thay đổi Infrastructure**: Thay `InMemory` → `MySQL`  
✅ **Dễ test**: Có thể switch giữa InMemory và MySQL bằng configuration  
✅ **Dễ mở rộng**: Thêm PostgreSQL, MongoDB chỉ cần tạo implementations mới  

---

## Testing với MySQL

Để test với MySQL, bạn có thể:

1. **Giữ cả 2 implementations**: InMemory cho unit test, MySQL cho integration test
2. **Dùng Testcontainers**: Tự động tạo MySQL container cho test
3. **Profile-based**: Dùng Spring profiles để switch giữa InMemory và MySQL

---

## Lưu ý

- **Mappers**: Cần convert giữa JPA Entities và Domain Objects
- **Transactions**: Có thể cần `@Transactional` ở service layer
- **Lazy Loading**: Cẩn thận với JPA lazy loading khi convert sang domain
- **Performance**: Cân nhắc caching nếu cần

---

## Kết luận

Với Clean Architecture, việc thay đổi từ InMemory sang MySQL **chỉ ảnh hưởng Infrastructure layer**. Application và Domain layers hoàn toàn không thay đổi, đảm bảo business logic được bảo vệ và dễ test.


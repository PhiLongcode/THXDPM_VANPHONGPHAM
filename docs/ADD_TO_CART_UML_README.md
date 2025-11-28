# UML Diagram cho Use Case: ADD TO CART

## Mô tả

File này chứa các UML diagram chi tiết thể hiện sự phụ thuộc giữa các class và các tầng trong Clean Architecture cho use case **ADD TO CART**.

## Files

1. **ADD_TO_CART_UML_DIAGRAM.puml** - PlantUML diagram chi tiết
2. **ADD_TO_CART_UML_SIMPLIFIED.puml** - PlantUML diagram đơn giản hơn (component level)

## Cách sử dụng

### Với PlantUML

1. **Online**: Truy cập [PlantUML Online Server](http://www.plantuml.com/plantuml/uml/) và paste nội dung file `.puml`

2. **VS Code**: Cài extension "PlantUML" và mở file `.puml`, nhấn `Alt+D` để preview

3. **IntelliJ IDEA**: Cài plugin "PlantUML integration" và preview trực tiếp

4. **Command line**:
```bash
# Cài đặt PlantUML (cần Java)
# Windows: choco install plantuml
# Mac: brew install plantuml
# Linux: sudo apt-get install plantuml

# Generate PNG
plantuml docs/ADD_TO_CART_UML_DIAGRAM.puml

# Generate SVG
plantuml -tsvg docs/ADD_TO_CART_UML_DIAGRAM.puml
```

### Với Draw.io

1. Mở [draw.io](https://app.diagrams.net/)
2. File → Import → chọn file `.puml` (draw.io hỗ trợ import PlantUML)
3. Hoặc vẽ thủ công dựa trên cấu trúc trong file PlantUML

## Cấu trúc Clean Architecture

### 1. Interfaces Layer (Outermost)
- **AddToCartController**: REST controller nhận request từ client
- **AddItemRequest**: DTO cho HTTP request

### 2. Application Layer
- **AddItemToCartUseCase**: Interface định nghĩa use case
- **AddItemToCartService**: Implementation của use case
- **AddItemToCartRequest/Response**: DTOs cho application layer
- **CartRepository** (Port): Interface cho repository
- **InventoryGateway** (Port): Interface cho external service
- **ApplicationConfig**: Dependency injection configuration

### 3. Domain Layer (Core)
- **Cart**: Entity chính
- **CartItem**: Entity con
- **Value Objects**: CartId, UserId, ProductId, Quantity, Money, TaxRate, InventorySnapshot
- **Result<T>**: Wrapper cho success/failure
- **DomainException**: Base exception
- **DomainEvent**: Event interface

### 4. Infrastructure Layer
- **InMemoryCartRepository**: Implementation của CartRepository
- **InMemoryInventoryGateway**: Implementation của InventoryGateway

## Dependency Rules

1. **Interfaces → Application**: Controllers chỉ phụ thuộc vào Use Cases
2. **Application → Domain**: Services sử dụng Domain Entities
3. **Application → Ports**: Services phụ thuộc vào interfaces, không phụ thuộc vào implementations
4. **Infrastructure → Application**: Implementations implement Ports
5. **Infrastructure → Domain**: Implementations sử dụng Domain Entities
6. **Domain**: Không phụ thuộc vào bất kỳ layer nào khác

## Flow của Use Case

```
1. Client → AddToCartController.addToCart()
2. Controller → AddItemToCartUseCase.execute()
3. Service → CartRepository.findByUserId() (hoặc tạo mới)
4. Service → InventoryGateway.fetch()
5. Service → Cart.addItem() (domain logic)
6. Service → CartRepository.save()
7. Service → AddItemToCartResponse.from()
8. Controller → ResponseEntity (JSON response)
```

## Color Coding

- 🔵 **Interfaces Layer**: Light Blue (#E1F5FF)
- 🟡 **Application Layer**: Light Orange (#FFF4E1)
- 🟢 **Domain Layer**: Light Green (#E8F5E9)
- 🔴 **Infrastructure Layer**: Light Pink (#FCE4EC)

## Notes

- Tất cả dependencies đều tuân theo **Dependency Inversion Principle**
- Domain layer hoàn toàn độc lập, không phụ thuộc vào framework
- Application layer chỉ phụ thuộc vào abstractions (interfaces)
- Infrastructure layer implement các abstractions từ Application layer


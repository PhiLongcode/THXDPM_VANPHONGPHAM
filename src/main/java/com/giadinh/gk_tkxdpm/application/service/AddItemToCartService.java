package com.giadinh.gk_tkxdpm.application.service;

import com.giadinh.gk_tkxdpm.application.port.output.CartRepository;
import com.giadinh.gk_tkxdpm.application.port.output.InventoryGateway;
import com.giadinh.gk_tkxdpm.application.usecase.AddItemToCartRequest;
import com.giadinh.gk_tkxdpm.application.usecase.AddItemToCartResponse;
import com.giadinh.gk_tkxdpm.application.usecase.AddItemToCartUseCase;
import com.giadinh.gk_tkxdpm.domain.Result;
import com.giadinh.gk_tkxdpm.domain.entity.cart.Cart;
import com.giadinh.gk_tkxdpm.domain.exception.DomainException;
import com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject.Quantity;
import com.giadinh.gk_tkxdpm.domain.entity.product.valueobject.ProductId;
import com.giadinh.gk_tkxdpm.domain.entity.user.valueobject.UserId;

public class AddItemToCartService implements AddItemToCartUseCase {
    private final CartRepository cartRepository;
    private final InventoryGateway inventoryGateway;

    public AddItemToCartService(final CartRepository cartRepository, final InventoryGateway inventoryGateway) {
        this.cartRepository = cartRepository;
        this.inventoryGateway = inventoryGateway;
    }

    @Override
    public Result<AddItemToCartResponse> execute(final AddItemToCartRequest request) {
        // Convert to domain objects - Value Objects sẽ tự validate
        // Nếu invalid, Value Objects sẽ throw IllegalArgumentException
        final ProductId productId;
        final Quantity quantity;
        final UserId userId;
        
        try {
            productId = ProductId.of(request.productId);
            quantity = Quantity.of(request.quantity);
            userId = UserId.of(request.userId);
        } catch (final IllegalArgumentException ex) {
            // Value Objects đã validate và parse, convert exception thành Result.fail
            return Result.fail(ex.getMessage());
        }

        // Resolve cart: tìm cart hiện có hoặc tạo mới
        final Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> Cart.create(userId));

        // Fetch inventory snapshot - nếu không tồn tại thì trả về lỗi
        return inventoryGateway.fetch(productId)
                .map(snapshot -> {
                    try {
                        // Domain logic: thêm item vào cart (business rules được enforce ở đây)
                        cart.addItem(snapshot, quantity);
                        return persistAndMap(cart);
                    } catch (final DomainException ex) {
                        // Domain exceptions đã có message phù hợp, chỉ cần convert sang Result
                        return Result.<AddItemToCartResponse>fail(ex.getMessage());
                    }
                })
                .orElseGet(() -> Result.<AddItemToCartResponse>fail("Sản phẩm không tồn tại trong hệ thống"));
    }

    private Result<AddItemToCartResponse> persistAndMap(final Cart cart) {
        final Cart saved = cartRepository.save(cart);
        return Result.ok(AddItemToCartResponse.from(saved));
    }
}
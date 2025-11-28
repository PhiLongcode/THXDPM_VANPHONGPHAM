package com.giadinh.gk_tkxdpm.interfaces.rest;

import com.giadinh.gk_tkxdpm.application.usecase.AddItemToCartRequest;
import com.giadinh.gk_tkxdpm.application.usecase.AddItemToCartResponse;
import com.giadinh.gk_tkxdpm.application.usecase.AddItemToCartUseCase;
import com.giadinh.gk_tkxdpm.domain.Result;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/carts")
public class AddToCartController {
    private final AddItemToCartUseCase useCase;

    public AddToCartController(AddItemToCartUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping("/add-item")
    public ResponseEntity<?> addToCart(
            @RequestBody final AddItemRequest request,
            @RequestHeader(value = "X-User-Id", required = false, defaultValue = "guest") final String userId) {
        // Backend tự inject userId từ authentication (giả lập bằng header)
        // Trong thực tế: lấy từ JWT/Session via @AuthenticationPrincipal
        final AddItemToCartRequest internalRequest = new AddItemToCartRequest(
                userId,
                request.productId(),
                request.quantity());

        final Result<AddItemToCartResponse> result = useCase.execute(internalRequest);

        if (result.isSuccess()) {
            final AddItemToCartResponse response = result.payload().orElseThrow();

            // Response theo pattern Fahasa - chi tiết và user-friendly
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Đã thêm vào giỏ hàng",
                    "cart", Map.of(
                            "cartId", response.cartId,
                            "itemCount", response.itemCount,
                            "total", response.total),
                    // Trả về items để frontend có thể update UI ngay
                    "items", response.items));
        }

        return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", result.errorMessage().orElse("Không thể thêm sản phẩm vào giỏ hàng")));
    }

    // Client chỉ gửi productId và quantity 
    // Validation được thực hiện ở Domain layer (Value Objects)
    public record AddItemRequest(
            String productId,
            String quantity) {
    }
}

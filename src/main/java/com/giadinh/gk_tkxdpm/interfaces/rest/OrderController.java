package com.giadinh.gk_tkxdpm.interfaces.rest;

import com.giadinh.gk_tkxdpm.application.usecase.PlaceOrderRequest;
import com.giadinh.gk_tkxdpm.application.usecase.PlaceOrderResponse;
import com.giadinh.gk_tkxdpm.application.usecase.PlaceOrderUseCase;
import com.giadinh.gk_tkxdpm.domain.Result;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final PlaceOrderUseCase placeOrderUseCase;

    public OrderController(final PlaceOrderUseCase placeOrderUseCase) {
        this.placeOrderUseCase = placeOrderUseCase;
    }

    @PostMapping
    public ResponseEntity<?> placeOrder(@RequestBody final PlaceOrderRequest request) {
        final Result<PlaceOrderResponse> result = placeOrderUseCase.execute(request.toRequest());
        if (result.isSuccess()) {
            return ResponseEntity.ok(result.payload().orElseThrow());
        }
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(result.errorMessage().orElse("Không thể đặt hàng")));
    }

    public record PlaceOrderRequest(
            String userId,
            String cartId,
            ShippingAddressRequest shippingAddress) {
        private com.giadinh.gk_tkxdpm.application.usecase.PlaceOrderRequest toRequest() {
            return new com.giadinh.gk_tkxdpm.application.usecase.PlaceOrderRequest(
                    userId,
                    cartId,
                    new com.giadinh.gk_tkxdpm.application.usecase.PlaceOrderRequest.ShippingAddressDto(
                            shippingAddress.recipientName,
                            shippingAddress.phoneNumber,
                            shippingAddress.streetAddress,
                            shippingAddress.ward,
                            shippingAddress.district,
                            shippingAddress.city,
                            shippingAddress.postalCode));
        }
    }

    public record ShippingAddressRequest(
            String recipientName,
            String phoneNumber,
            String streetAddress,
            String ward,
            String district,
            String city,
            String postalCode) {
    }

    public record ErrorResponse(String message) {
    }
}

package com.giadinh.gk_tkxdpm.application.service;

import com.giadinh.gk_tkxdpm.application.port.output.CartRepository;
import com.giadinh.gk_tkxdpm.application.port.output.InventoryGateway;
import com.giadinh.gk_tkxdpm.application.port.output.OrderRepository;
import com.giadinh.gk_tkxdpm.application.usecase.PlaceOrderRequest;
import com.giadinh.gk_tkxdpm.application.usecase.PlaceOrderResponse;
import com.giadinh.gk_tkxdpm.application.usecase.PlaceOrderUseCase;
import com.giadinh.gk_tkxdpm.domain.Result;
import com.giadinh.gk_tkxdpm.domain.entity.cart.Cart;
import com.giadinh.gk_tkxdpm.domain.entity.cart.CartItem;
import com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject.CartId;
import com.giadinh.gk_tkxdpm.domain.entity.order.Order;
import com.giadinh.gk_tkxdpm.domain.entity.order.OrderItem;
import com.giadinh.gk_tkxdpm.domain.entity.order.valueobject.ShippingAddress;
import com.giadinh.gk_tkxdpm.domain.entity.user.valueobject.UserId;
import com.giadinh.gk_tkxdpm.domain.exception.InvalidOrderException;
import java.util.ArrayList;
import java.util.List;

public class PlaceOrderService implements PlaceOrderUseCase {
    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final InventoryGateway inventoryGateway;

    public PlaceOrderService(
            final CartRepository cartRepository,
            final OrderRepository orderRepository,
            final InventoryGateway inventoryGateway) {
        this.cartRepository = cartRepository;
        this.orderRepository = orderRepository;
        this.inventoryGateway = inventoryGateway;
    }

    @Override
    public Result<PlaceOrderResponse> execute(final PlaceOrderRequest request) {
        try {
            // 1. Tìm cart
            final Cart cart = resolveCart(request);
            if (cart.items().isEmpty()) {
                return Result.fail("Giỏ hàng trống, không thể đặt hàng");
            }

            // 2. Validate inventory cho tất cả items
            for (final CartItem cartItem : cart.items()) {
                final var inventoryOpt = inventoryGateway.fetch(cartItem.productId());
                if (inventoryOpt.isEmpty()) {
                    return Result.fail("Sản phẩm " + cartItem.productId().value() + " không tồn tại");
                }
                final var inventory = inventoryOpt.get();
                if (!inventory.canFulfill(cartItem.quantity().value())) {
                    return Result.fail("Sản phẩm " + cartItem.productId().value() + " không đủ số lượng");
                }
            }

            // 3. Convert CartItems to OrderItems
            final List<OrderItem> orderItems = new ArrayList<>();
            for (final CartItem cartItem : cart.items()) {
                final var inventory = inventoryGateway.fetch(cartItem.productId()).get();
                orderItems.add(OrderItem.create(
                        cartItem.productId(),
                        cartItem.quantity(),
                        cartItem.unitPrice(),
                        inventory.productName() // Từ inventory snapshot
                ));
            }

            // 4. Create shipping address
            final var addressDto = request.shippingAddress();
            final ShippingAddress shippingAddress = new ShippingAddress(
                    addressDto.recipientName(),
                    addressDto.phoneNumber(),
                    addressDto.streetAddress(),
                    addressDto.ward(),
                    addressDto.district(),
                    addressDto.city(),
                    addressDto.postalCode());

            // 5. Create order
            final Order order = Order.create(cart.userId(), orderItems, shippingAddress);

            // 6. Save order
            final Order savedOrder = orderRepository.save(order);

            // 7. TODO: Clear cart (có thể implement sau)
            // cartRepository.clearCart(cart.id());

            // 8. Map to response
            return Result.ok(mapToResponse(savedOrder));

        } catch (final InvalidOrderException ex) {
            return Result.fail(ex.getMessage());
        } catch (final Exception ex) {
            return Result.fail("Có lỗi xảy ra khi đặt hàng: " + ex.getMessage());
        }
    }

    private Cart resolveCart(final PlaceOrderRequest request) {
        final String userIdRaw = request.userId();
        if (userIdRaw != null && !userIdRaw.isBlank()) {
            final UserId userId = UserId.of(userIdRaw);
            return cartRepository.findByUserId(userId)
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy giỏ hàng của người dùng"));
        }

        final String cartIdRaw = request.cartId();
        if (cartIdRaw != null && !cartIdRaw.isBlank()) {
            final CartId cartId = CartId.of(cartIdRaw);
            return cartRepository.findById(cartId)
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy giỏ hàng"));
        }

        throw new IllegalArgumentException("Phải cung cấp userId hoặc cartId");
    }

    private PlaceOrderResponse mapToResponse(final Order order) {
        final var itemDtos = order.items().stream()
                .map(item -> new PlaceOrderResponse.OrderItemDto(
                        item.productId().value(),
                        item.productName(),
                        item.quantity().value(),
                        item.unitPrice().amount(),
                        item.lineTotal().amount()))
                .toList();

        final var addressDto = new PlaceOrderResponse.ShippingAddressDto(
                order.shippingAddress().recipientName(),
                order.shippingAddress().phoneNumber(),
                order.shippingAddress().fullAddress());

        return new PlaceOrderResponse(
                order.id().value(),
                order.userId().value(),
                itemDtos,
                order.status().displayName(),
                addressDto,
                order.calculateTotal().amount(),
                order.createdAt());
    }
}

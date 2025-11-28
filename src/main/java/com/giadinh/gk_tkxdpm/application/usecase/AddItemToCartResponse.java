package com.giadinh.gk_tkxdpm.application.usecase;

import com.giadinh.gk_tkxdpm.domain.entity.cart.Cart;
import java.util.List;

/**
 * Response theo pattern Fahasa - bao gồm chi tiết sản phẩm và cart summary
 * Tất cả giá trị đều là String để dễ serialize/deserialize
 */
public final class AddItemToCartResponse {
    public final String cartId;
    public final String userId;
    public final String subtotal;
    public final String totalTax;
    public final String total;
    public final String itemCount;
    public final List<CartLine> items;

    public AddItemToCartResponse(
            final String cartId,
            final String userId,
            final String subtotal,
            final String totalTax,
            final String total,
            final String itemCount,
            final List<CartLine> items) {
        this.cartId = cartId;
        this.userId = userId;
        this.subtotal = subtotal;
        this.totalTax = totalTax;
        this.total = total;
        this.itemCount = itemCount;
        this.items = items;
    }

    public static AddItemToCartResponse from(final Cart cart) {
        final List<CartLine> lines = cart.items().stream()
                .map(cartItem -> new CartLine(
                        cartItem.productId().value(),
                        String.valueOf(cartItem.quantity().value()),
                        cartItem.unitPrice().asBigDecimal().toString(),
                        cartItem.lineSubtotal().asBigDecimal().toString(),
                        cartItem.lineTax().asBigDecimal().toString(),
                        cartItem.lineTotal().asBigDecimal().toString()))
                .toList();

        return new AddItemToCartResponse(
                cart.id().value(),
                cart.userId().value(),
                cart.subtotal().asBigDecimal().toString(),
                cart.totalTax().asBigDecimal().toString(),
                cart.total().asBigDecimal().toString(),
                String.valueOf(cart.items().size()),
                lines);
    }

    /**
     * Cart line item - simplified product info with tax breakdown
     * Trong thực tế, nên enrich thêm: productName, image, discount từ
     * ProductService
     */
    public static final class CartLine {
        public final String productId;
        public final String quantity;
        public final String unitPrice;
        public final String lineSubtotal;
        public final String lineTax;
        public final String lineTotal;

        public CartLine(
                final String productId,
                final String quantity,
                final String unitPrice,
                final String lineSubtotal,
                final String lineTax,
                final String lineTotal) {
            this.productId = productId;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
            this.lineSubtotal = lineSubtotal;
            this.lineTax = lineTax;
            this.lineTotal = lineTotal;
        }
    }
}

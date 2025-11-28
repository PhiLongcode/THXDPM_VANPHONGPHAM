package com.giadinh.gk_tkxdpm.domain.entity.cart;

import com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject.Money;
import com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject.Quantity;
import com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject.TaxRate;
import com.giadinh.gk_tkxdpm.domain.entity.product.valueobject.ProductId;

public final class CartItem {
    private final ProductId productId;
    private Quantity quantity;
    private final Money unitPrice;
    private final TaxRate taxRate; // Snapshot thuế suất tại thời điểm thêm vào giỏ

    private CartItem(final ProductId productId, final Quantity quantity, final Money unitPrice, final TaxRate taxRate) {
        // Không cần validate null vì Value Objects (ProductId, Quantity, Money) đã đảm bảo không null
        // Chỉ cần fallback cho taxRate (có thể null)
        this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.taxRate = taxRate != null ? taxRate : TaxRate.ZERO;
    }

    static CartItem create(final ProductId productId, final Quantity quantity, final Money unitPrice, final TaxRate taxRate) {
        return new CartItem(productId, quantity, unitPrice, taxRate);
    }

    public ProductId productId() {
        return productId;
    }

    public Quantity quantity() {
        return quantity;
    }

    public Money unitPrice() {
        return unitPrice;
    }

    public TaxRate taxRate() {
        return taxRate;
    }

    /**
     * Tính tổng tiền dòng chưa có thuế (subtotal)
     */
    public Money lineSubtotal() {
        return unitPrice.multiply(quantity.value());
    }

    /**
     * Tính số tiền thuế của dòng
     */
    public Money lineTax() {
        final Money subtotal = lineSubtotal();
        return taxRate.calculateTax(subtotal);
    }

    /**
     * Tính tổng tiền dòng bao gồm thuế (total)
     */
    public Money lineTotal() {
        final Money subtotal = lineSubtotal();
        return taxRate.applyTo(subtotal);
    }

    void increaseQuantity(final Quantity increment) {
        this.quantity = this.quantity.add(increment);
    }
}


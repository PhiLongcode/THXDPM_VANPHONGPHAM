package com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject;

import com.giadinh.gk_tkxdpm.domain.entity.product.valueobject.ProductId;
import java.util.Objects;

public final class InventorySnapshot {
    private final ProductId productId;
    private final int availableQuantity;
    private final Money unitPrice;
    private final String productName;
    private final TaxRate taxRate;

    public InventorySnapshot(
        final ProductId productId,
        final int availableQuantity,
        final Money unitPrice
    ) {
        this(productId, availableQuantity, unitPrice, productId.value(), TaxRate.ZERO);
    }

    public InventorySnapshot(
        final ProductId productId,
        final int availableQuantity,
        final Money unitPrice,
        final String productName
    ) {
        this(productId, availableQuantity, unitPrice, productName, TaxRate.ZERO);
    }

    public InventorySnapshot(
        final ProductId productId,
        final int availableQuantity,
        final Money unitPrice,
        final String productName,
        final TaxRate taxRate
    ) {
        this.productId = Objects.requireNonNull(productId, "ID sản phẩm không được null");
        this.availableQuantity = availableQuantity;
        this.unitPrice = Objects.requireNonNull(unitPrice, "Giá sản phẩm không được null");
        this.productName = (productName == null || productName.isBlank())
            ? productId.value()
            : productName;
        this.taxRate = taxRate != null ? taxRate : TaxRate.ZERO;
        if (availableQuantity < 0) {
            throw new IllegalArgumentException("Số lượng tồn kho không được âm");
        }
    }

    public ProductId productId() {
        return productId;
    }

    public int availableQuantity() {
        return availableQuantity;
    }

    public Money unitPrice() {
        return unitPrice;
    }

    public String productName() {
        return productName;
    }

    public boolean isOutOfStock() {
        return availableQuantity <= 0;
    }

    public boolean canFulfill(final int requestedQuantity) {
        return availableQuantity >= requestedQuantity;
    }

    public TaxRate taxRate() {
        return taxRate;
    }
}


package com.giadinh.gk_tkxdpm.infrastructure.gateway;

import com.giadinh.gk_tkxdpm.application.port.output.InventoryGateway;
import com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject.InventorySnapshot;
import com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject.Money;
import com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject.TaxRate;
import com.giadinh.gk_tkxdpm.domain.entity.product.valueobject.ProductId;
import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryInventoryGateway implements InventoryGateway {
    private final Map<String, InventorySnapshot> inventory = new ConcurrentHashMap<>();

    public InMemoryInventoryGateway() {
        inventory.put("SKU-1", new InventorySnapshot(ProductId.of("SKU-1"), 5, Money.of(new BigDecimal("50.00")),
                "Product SKU-1"));
        inventory.put("SKU-2", new InventorySnapshot(ProductId.of("SKU-2"), 10, Money.of(new BigDecimal("15.00")),
                "Product SKU-2", TaxRate.percentage(10)));
    }

    @Override
    public Optional<InventorySnapshot> fetch(final ProductId productId) {
        return Optional.ofNullable(inventory.get(productId.value()));
    }

    public void upsert(final String productId, final int available, final BigDecimal price) {
        inventory.put(productId, new InventorySnapshot(ProductId.of(productId), available, Money.of(price),
                productId, TaxRate.percentage(10)));
    }
}

package com.giadinh.gk_tkxdpm.application.port.output;

import com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject.InventorySnapshot;
import com.giadinh.gk_tkxdpm.domain.entity.product.valueobject.ProductId;
import java.util.Optional;

public interface InventoryGateway {
    Optional<InventorySnapshot> fetch(ProductId productId);
}


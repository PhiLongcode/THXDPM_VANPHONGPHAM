package com.giadinh.gk_tkxdpm.domain.entity.product.valueobject;

import com.giadinh.gk_tkxdpm.domain.shared.Identifier;

public final class ProductId extends Identifier {
    private ProductId(final String value) {
        super(value);
    }

    public static ProductId of(final String value) {
        return new ProductId(value);
    }
}


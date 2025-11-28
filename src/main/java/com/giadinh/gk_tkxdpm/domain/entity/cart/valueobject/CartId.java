package com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject;

import com.giadinh.gk_tkxdpm.domain.shared.Identifier;

public final class CartId extends Identifier {
    private CartId(final String value) {
        super(value);
    }

    public static CartId of(final String value) {
        return new CartId(value);
    }

    public static CartId newId() {
        return new CartId(random());
    }
}


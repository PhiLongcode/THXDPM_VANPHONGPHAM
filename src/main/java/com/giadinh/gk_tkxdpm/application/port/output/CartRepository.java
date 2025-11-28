package com.giadinh.gk_tkxdpm.application.port.output;

import com.giadinh.gk_tkxdpm.domain.entity.cart.Cart;
import com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject.CartId;
import com.giadinh.gk_tkxdpm.domain.entity.user.valueobject.UserId;
import java.util.Optional;

public interface CartRepository {
    Optional<Cart> findById(CartId cartId);

    Optional<Cart> findByUserId(UserId userId);

    Cart save(Cart cart);
}


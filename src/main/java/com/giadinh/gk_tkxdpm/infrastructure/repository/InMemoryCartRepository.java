package com.giadinh.gk_tkxdpm.infrastructure.repository;

import com.giadinh.gk_tkxdpm.application.port.output.CartRepository;
import com.giadinh.gk_tkxdpm.domain.entity.cart.Cart;
import com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject.CartId;
import com.giadinh.gk_tkxdpm.domain.entity.user.valueobject.UserId;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryCartRepository implements CartRepository {
    private final Map<String, Cart> cartsByUser = new ConcurrentHashMap<>();
    private final Map<String, Cart> cartsById = new ConcurrentHashMap<>();

    @Override
    public Optional<Cart> findById(final CartId cartId) {
        return Optional.ofNullable(cartsById.get(cartId.value()));
    }

    @Override
    public Optional<Cart> findByUserId(final UserId userId) {
        return Optional.ofNullable(cartsByUser.get(userId.value()));
    }

    @Override
    public Cart save(final Cart cart) {
        cartsById.put(cart.id().value(), cart);
        cartsByUser.put(cart.userId().value(), cart);
        return cart;
    }
}


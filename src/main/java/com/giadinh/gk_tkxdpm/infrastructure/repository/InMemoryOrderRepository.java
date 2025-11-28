package com.giadinh.gk_tkxdpm.infrastructure.repository;

import com.giadinh.gk_tkxdpm.application.port.output.OrderRepository;
import com.giadinh.gk_tkxdpm.domain.entity.order.Order;
import com.giadinh.gk_tkxdpm.domain.entity.order.valueobject.OrderId;
import com.giadinh.gk_tkxdpm.domain.entity.user.valueobject.UserId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryOrderRepository implements OrderRepository {
    private final Map<String, Order> ordersById = new ConcurrentHashMap<>();
    private final Map<String, List<Order>> ordersByUserId = new ConcurrentHashMap<>();

    @Override
    public Optional<Order> findById(final OrderId orderId) {
        return Optional.ofNullable(ordersById.get(orderId.value()));
    }

    @Override
    public List<Order> findByUserId(final UserId userId) {
        return ordersByUserId.getOrDefault(userId.value(), List.of());
    }

    @Override
    public Order save(final Order order) {
        ordersById.put(order.id().value(), order);
        ordersByUserId.computeIfAbsent(order.userId().value(), k -> new ArrayList<>()).add(order);
        return order;
    }
}

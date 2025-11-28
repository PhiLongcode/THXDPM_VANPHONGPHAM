package com.giadinh.gk_tkxdpm.application.port.output;

import com.giadinh.gk_tkxdpm.domain.entity.order.Order;
import com.giadinh.gk_tkxdpm.domain.entity.order.valueobject.OrderId;
import com.giadinh.gk_tkxdpm.domain.entity.user.valueobject.UserId;
import java.util.List;
import java.util.Optional;

public interface OrderRepository {
    Optional<Order> findById(OrderId orderId);

    List<Order> findByUserId(UserId userId);

    Order save(Order order);
}

package com.giadinh.gk_tkxdpm.application.config;

import com.giadinh.gk_tkxdpm.application.port.output.CartRepository;
import com.giadinh.gk_tkxdpm.application.port.output.InventoryGateway;
import com.giadinh.gk_tkxdpm.application.port.output.OrderRepository;
import com.giadinh.gk_tkxdpm.application.service.AddItemToCartService;
import com.giadinh.gk_tkxdpm.application.service.PlaceOrderService;
import com.giadinh.gk_tkxdpm.application.usecase.AddItemToCartUseCase;
import com.giadinh.gk_tkxdpm.application.usecase.PlaceOrderUseCase;
import com.giadinh.gk_tkxdpm.infrastructure.gateway.InMemoryInventoryGateway;
import com.giadinh.gk_tkxdpm.infrastructure.repository.InMemoryCartRepository;
import com.giadinh.gk_tkxdpm.infrastructure.repository.InMemoryOrderRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationConfig {

    @Bean
    public CartRepository cartRepository() {
        return new InMemoryCartRepository();
    }

    @Bean
    public InventoryGateway inventoryGateway() {
        return new InMemoryInventoryGateway();
    }

    @Bean
    public OrderRepository orderRepository() {
        return new InMemoryOrderRepository();
    }

    @Bean
    public AddItemToCartUseCase addItemToCartUseCase(
        final CartRepository cartRepository,
        final InventoryGateway inventoryGateway
    ) {
        return new AddItemToCartService(cartRepository, inventoryGateway);
    }

    @Bean
    public PlaceOrderUseCase placeOrderUseCase(
        final CartRepository cartRepository,
        final OrderRepository orderRepository,
        final InventoryGateway inventoryGateway
    ) {
        return new PlaceOrderService(cartRepository, orderRepository, inventoryGateway);
    }
}


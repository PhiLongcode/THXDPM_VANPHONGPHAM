package com.giadinh.gk_tkxdpm.application.usecase;

import com.giadinh.gk_tkxdpm.domain.Result;

public interface PlaceOrderUseCase {
    Result<PlaceOrderResponse> execute(PlaceOrderRequest request);
}

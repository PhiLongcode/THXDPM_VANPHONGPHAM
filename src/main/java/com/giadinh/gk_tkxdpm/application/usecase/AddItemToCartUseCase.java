package com.giadinh.gk_tkxdpm.application.usecase;

import com.giadinh.gk_tkxdpm.domain.Result;

public interface AddItemToCartUseCase {
    Result<AddItemToCartResponse> execute(AddItemToCartRequest request);
}


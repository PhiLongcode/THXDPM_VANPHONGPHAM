package com.giadinh.gk_tkxdpm.application.usecase;

public record PlaceOrderRequest(
                String userId,
                String cartId,
                ShippingAddressDto shippingAddress) {
        public record ShippingAddressDto(
                        String recipientName,
                        String phoneNumber,
                        String streetAddress,
                        String ward,
                        String district,
                        String city,
                        String postalCode) {
        }
}

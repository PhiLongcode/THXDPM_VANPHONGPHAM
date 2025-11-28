package com.giadinh.gk_tkxdpm.domain.entity.order.valueobject;

public record ShippingAddress(
    String recipientName,
    String phoneNumber,
    String streetAddress,
    String ward,
    String district,
    String city,
    String postalCode
) {
    public ShippingAddress {
        if (recipientName == null || recipientName.isBlank()) {
            throw new IllegalArgumentException("Tên người nhận không được để trống");
        }
        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new IllegalArgumentException("Số điện thoại không được để trống");
        }
        if (streetAddress == null || streetAddress.isBlank()) {
            throw new IllegalArgumentException("Địa chỉ không được để trống");
        }
        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException("Thành phố không được để trống");
        }
    }

    public String fullAddress() {
        final StringBuilder sb = new StringBuilder(streetAddress);
        if (ward != null && !ward.isBlank()) {
            sb.append(", ").append(ward);
        }
        if (district != null && !district.isBlank()) {
            sb.append(", ").append(district);
        }
        sb.append(", ").append(city);
        if (postalCode != null && !postalCode.isBlank()) {
            sb.append(" ").append(postalCode);
        }
        return sb.toString();
    }
}

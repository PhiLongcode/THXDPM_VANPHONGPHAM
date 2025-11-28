package com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Value Object đại diện cho thuế suất (tax rate)
 * Ví dụ: 10% = 0.10, 5% = 0.05
 */
public final class TaxRate {
    public static final TaxRate ZERO = new TaxRate(BigDecimal.ZERO);
    
    private final BigDecimal rate; // 0.00 đến 1.00 (0% đến 100%)

    private TaxRate(final BigDecimal rate) {
        if (rate == null) {
            throw new IllegalArgumentException("Tax rate cannot be null");
        }
        if (rate.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Tax rate cannot be negative");
        }
        if (rate.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException("Tax rate cannot exceed 100% (1.00)");
        }
        // Làm tròn đến 4 chữ số thập phân (ví dụ: 0.1000 = 10%)
        this.rate = rate.setScale(4, RoundingMode.HALF_UP);
    }

    /**
     * Tạo TaxRate từ BigDecimal
     * @param rate giá trị từ 0.00 đến 1.00 (ví dụ: 0.10 = 10%)
     */
    public static TaxRate of(final BigDecimal rate) {
        return new TaxRate(rate);
    }

    /**
     * Tạo TaxRate từ phần trăm
     * @param percentage giá trị phần trăm (ví dụ: 10 = 10%)
     */
    public static TaxRate percentage(final int percentage) {
        if (percentage < 0 || percentage > 100) {
            throw new IllegalArgumentException("Percentage must be between 0 and 100");
        }
        return new TaxRate(BigDecimal.valueOf(percentage).divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP));
    }

    /**
     * Tính số tiền thuế từ một số tiền
     * @param amount số tiền cần tính thuế
     * @return số tiền thuế
     */
    public Money calculateTax(final Money amount) {
        Objects.requireNonNull(amount, "amount");
        final BigDecimal taxAmount = amount.amount().multiply(rate);
        return Money.of(taxAmount);
    }

    /**
     * Tính tổng tiền bao gồm thuế
     * @param amount số tiền chưa có thuế
     * @return tổng tiền bao gồm thuế
     */
    public Money applyTo(final Money amount) {
        Objects.requireNonNull(amount, "amount");
        final BigDecimal totalAmount = amount.amount().multiply(BigDecimal.ONE.add(rate));
        return Money.of(totalAmount);
    }

    public BigDecimal rate() {
        return rate;
    }

    public BigDecimal asPercentage() {
        return rate.multiply(BigDecimal.valueOf(100));
    }

    public boolean isZero() {
        return rate.compareTo(BigDecimal.ZERO) == 0;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final TaxRate taxRate = (TaxRate) o;
        return rate.equals(taxRate.rate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rate);
    }

    @Override
    public String toString() {
        return rate.multiply(BigDecimal.valueOf(100)).setScale(2, RoundingMode.HALF_UP) + "%";
    }
}


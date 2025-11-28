package com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public final class Money implements Comparable<Money> {
    public static final Money ZERO = new Money(BigDecimal.ZERO);

    private final BigDecimal amount;

    private Money(final BigDecimal amount) {
        this.amount = amount.setScale(2, RoundingMode.HALF_UP);
    }

    public static Money of(final BigDecimal value) {
        Objects.requireNonNull(value, "Giá trị tiền tệ không được null");
        return new Money(value);
    }

    public static Money of(final long value) {
        return new Money(BigDecimal.valueOf(value));
    }

    public Money add(final Money other) {
        return new Money(amount.add(other.amount));
    }

    public Money multiply(final int factor) {
        return new Money(amount.multiply(BigDecimal.valueOf(factor)));
    }

    public BigDecimal asBigDecimal() {
        return amount;
    }

    public BigDecimal amount() {
        return amount;
    }

    @Override
    public int compareTo(final Money other) {
        return amount.compareTo(other.amount);
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final Money money = (Money) o;
        return amount.equals(money.amount);
    }

    @Override
    public int hashCode() {
        return amount.hashCode();
    }

    @Override
    public String toString() {
        return amount.toString();
    }
}


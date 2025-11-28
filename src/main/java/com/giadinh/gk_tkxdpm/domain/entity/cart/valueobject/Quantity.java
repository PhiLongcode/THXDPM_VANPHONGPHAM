package com.giadinh.gk_tkxdpm.domain.entity.cart.valueobject;

import java.util.Objects;

public final class Quantity implements Comparable<Quantity> {
    private final int value;

    private Quantity(final int value) {
        if (value <= 0) {
            throw new IllegalArgumentException("Số lượng phải lớn hơn 0");
        }
        this.value = value;
    }

    public static Quantity of(final int value) {
        return new Quantity(value);
    }

    public static Quantity of(final String value) {
        try {
            return new Quantity(Integer.parseInt(value));
        } catch (final NumberFormatException ex) {
            throw new IllegalArgumentException("Số lượng phải là một số nguyên hợp lệ", ex);
        }
    }

    public int value() {
        return value;
    }

    public Quantity add(final Quantity other) {
        return new Quantity(this.value + other.value);
    }

    @Override
    public int compareTo(final Quantity other) {
        return Integer.compare(this.value, other.value);
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final Quantity quantity = (Quantity) o;
        return value == quantity.value;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return Integer.toString(value);
    }
}


package com.preemptive.dasho.support.json;

import java.math.BigDecimal;

public final class StringBackedNumber
extends Number {
    private final String value;

    public StringBackedNumber(String param1) {
        this.value = param1;
    }

    @Override
    public int intValue() {
        try {
            return Integer.parseInt(this.value);
        }
        catch (NumberFormatException numberFormatException) {}
        try {
            return (int)Long.parseLong(this.value);
        }
        catch (NumberFormatException numberFormatException) {
            return new BigDecimal(this.value).intValue();
        }
    }

    @Override
    public long longValue() {
        long l;
        try {
            l = Long.parseLong(this.value);
        }
        catch (NumberFormatException numberFormatException) {
            return new BigDecimal(this.value).longValue();
        }
        return l;
    }

    @Override
    public float floatValue() {
        return Float.parseFloat(this.value);
    }

    @Override
    public double doubleValue() {
        return Double.parseDouble(this.value);
    }

    public String toString() {
        return this.value;
    }

    public int hashCode() {
        return this.value.hashCode();
    }

    public boolean equals(Object param1) {
        if (this == param1) {
            return true;
        }
        if (!(param1 instanceof StringBackedNumber)) return false;
        StringBackedNumber v2 = (StringBackedNumber)param1;
        if (this.value == v2.value) return true;
        if (!this.value.equals(v2.value)) return false;
        return true;
    }
}

package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.support.json.JsonElement;
import com.preemptive.dasho.support.validation.Preconditions6;
import com.preemptive.dasho.support.json.StringBackedNumber;
import java.math.BigInteger;

public final class ScalarValueNode
extends JsonElement {
    private final Object value;

    public ScalarValueNode(Boolean param1) {
        this.value = Preconditions6.checkNotNull(param1);
    }

    public ScalarValueNode(Number param1) {
        this.value = Preconditions6.checkNotNull(param1);
    }

    public ScalarValueNode(String param1) {
        this.value = Preconditions6.checkNotNull(param1);
    }

    public boolean isBoolean() {
        return this.value instanceof Boolean;
    }

    @Override
    public boolean asBoolean() {
        if (this.isBoolean()) {
            return (Boolean)this.value;
        }
        return Boolean.parseBoolean(this.getAsString());
    }

    public boolean isNumber() {
        return this.value instanceof Number;
    }

    public Number asNumber() {
        Number number;
        if (this.value instanceof String) {
            number = new StringBackedNumber((String)this.value);
            return number;
        }
        number = (Number)this.value;
        return number;
    }

    public boolean isString() {
        return this.value instanceof String;
    }

    @Override
    public String getAsString() {
        if (this.isNumber()) {
            return this.asNumber().toString();
        }
        if (this.isBoolean()) {
            return ((Boolean)this.value).toString();
        }
        return (String)this.value;
    }

    public double asDouble() {
        double d;
        if (this.isNumber()) {
            d = this.asNumber().doubleValue();
            return d;
        }
        d = Double.parseDouble(this.getAsString());
        return d;
    }

    public long asLong() {
        long l;
        if (this.isNumber()) {
            l = this.asNumber().longValue();
            return l;
        }
        l = Long.parseLong(this.getAsString());
        return l;
    }

    @Override
    public int deepHashCode() {
        int n;
        if (this.isNumber()) {
            n = this.asNumber().intValue();
            return n;
        }
        n = Integer.parseInt(this.getAsString());
        return n;
    }

    public int hashCode() {
        if (this.value == null) {
            return 31;
        }
        if (ScalarValueNode.isIntegral(this)) {
            long v1;
            long l = v1 = this.asNumber().longValue();
            return (int)(l ^ l >>> 32);
        }
        if (!(this.value instanceof Number)) {
            return this.value.hashCode();
        }
        long v1 = Double.doubleToLongBits(this.asNumber().doubleValue());
        return (int)(v1 ^ v1 >>> 32);
    }

    public boolean equals(Object param1) {
        double v5;
        if (this == param1) {
            return true;
        }
        if (param1 == null) return false;
        if (this.getClass() != param1.getClass()) {
            return false;
        }
        ScalarValueNode v2 = (ScalarValueNode)param1;
        if (this.value == null) {
            if (v2.value != null) return false;
            return true;
        }
        if (ScalarValueNode.isIntegral(this) && ScalarValueNode.isIntegral(v2)) {
            if (this.asNumber().longValue() != v2.asNumber().longValue()) return false;
            return true;
        }
        if (!(this.value instanceof Number)) return this.value.equals(v2.value);
        if (!(v2.value instanceof Number)) return this.value.equals(v2.value);
        double v3 = this.asNumber().doubleValue();
        if (v3 == (v5 = v2.asNumber().doubleValue())) return true;
        if (!Double.isNaN(v3)) return false;
        if (Double.isNaN(v5)) return true;
        return false;
    }

    private static boolean isIntegral(ScalarValueNode param0) {
        if (!(param0.value instanceof Number)) return false;
        Number v1 = (Number)param0.value;
        if (v1 instanceof BigInteger) return true;
        if (v1 instanceof Long) return true;
        if (v1 instanceof Integer) return true;
        if (v1 instanceof Short) return true;
        if (!(v1 instanceof Byte)) return false;
        return true;
    }
}

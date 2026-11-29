package com.preemptive.dasho;

import com.preemptive.dasho.ValueHolder;
import java.io.Serializable;

public class ObjectHolder<T>
implements ValueHolder<T>,
Serializable {
    private static final long serialVersionUID = 86241875189L;
    private T value;

    public T get() {
        return this.value;
    }

    public void set(T param1) {
        this.value = param1;
    }

    public boolean equals(Object param1) {
        if (param1 == null) {
            return false;
        }
        if (this == param1) {
            return true;
        }
        if (this.getClass() == param1.getClass()) {
            ObjectHolder v2 = (ObjectHolder)param1;
            return this.value.equals(v2.value);
        }
        return false;
    }

    public int hashCode() {
        return this.value == null ? 0 : this.value.hashCode();
    }

    public String toString() {
        if (this.value == null) {
            return "null";
        }
        String string = this.value.toString();
        return string;
    }
}


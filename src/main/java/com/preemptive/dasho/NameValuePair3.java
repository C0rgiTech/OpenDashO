package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.HashCodeHelper;
import com.preemptive.dasho.NameValuePair2;
import java.io.Serializable;

public class NameValuePair3
implements NameValuePair2,
Cloneable,
Serializable {
    private static final long serialVersionUID = -6437800749411518984L;
    private final String name;
    private final String value;

    public NameValuePair3(String param1, String param2) {
        this.name = ArgumentAssertions.checkNotNull(param1, "Name");
        this.value = param2;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public String getValue() {
        return this.value;
    }

    public String toString() {
        if (this.value == null) {
            return this.name;
        }
        int v1 = this.name.length() + 1 + this.value.length();
        StringBuilder v2 = new StringBuilder(v1);
        v2.append(this.name);
        v2.append("=");
        v2.append(this.value);
        return v2.toString();
    }

    public boolean equals(Object param1) {
        if (this == param1) {
            return true;
        }
        if (!(param1 instanceof NameValuePair2)) return false;
        NameValuePair3 v2 = (NameValuePair3)param1;
        if (!this.name.equals(v2.name)) return false;
        if (!HashCodeHelper.equals(this.value, v2.value)) return false;
        return true;
    }

    public int hashCode() {
        int v1 = HashCodeHelper.hashObject(17, this.name);
        v1 = HashCodeHelper.hashObject(v1, this.value);
        return v1;
    }

    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }
}


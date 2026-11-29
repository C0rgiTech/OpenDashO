package com.preemptive.dasho.bytecode.model;

import com.preemptive.dasho.app.ArgumentAssertions;

public final class TypedStringValue {
    private final String value;
    private final int typeCode;

    public TypedStringValue(String param1, int param2) {
        this.value = ArgumentAssertions.checkNotNull(param1, "Value");
        this.typeCode = ArgumentAssertions.checkPositiveInt(param2, "Type");
    }

    public int getTypeCode() {
        return this.typeCode;
    }

    public String getValue() {
        return this.value;
    }

    public String toString() {
        return this.value;
    }
}

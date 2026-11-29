package com.preemptive.dasho.bytecode.model;

import com.preemptive.dasho.android.dex.BooleanValueType;

public final class BooleanType
extends BooleanValueType {
    public static BooleanType INSTANCE = new BooleanType();

    private BooleanType() {
    }

    public String toString() {
        return "Z";
    }

    @Override
    public char getTypeChar() {
        return 'Z';
    }
}

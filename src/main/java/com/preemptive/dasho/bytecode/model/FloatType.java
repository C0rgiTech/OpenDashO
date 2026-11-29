package com.preemptive.dasho.bytecode.model;

import com.preemptive.dasho.android.dex.BooleanValueType;

public final class FloatType
extends BooleanValueType {
    public static FloatType INSTANCE = new FloatType();

    private FloatType() {
    }

    public String toString() {
        return "F";
    }

    @Override
    public char getTypeChar() {
        return 'F';
    }
}

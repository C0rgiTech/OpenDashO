package com.preemptive.dasho.bytecode.model;

import com.preemptive.dasho.android.dex.BooleanValueType;

public final class IntType
extends BooleanValueType {
    public static IntType INSTANCE = new IntType();

    private IntType() {
    }

    public String toString() {
        return "I";
    }

    @Override
    public char getTypeChar() {
        return 'I';
    }
}

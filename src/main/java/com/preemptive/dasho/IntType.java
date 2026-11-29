package com.preemptive.dasho;

import com.preemptive.dasho.BooleanValueType;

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


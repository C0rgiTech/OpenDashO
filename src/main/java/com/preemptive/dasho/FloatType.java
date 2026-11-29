package com.preemptive.dasho;

import com.preemptive.dasho.BooleanValueType;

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


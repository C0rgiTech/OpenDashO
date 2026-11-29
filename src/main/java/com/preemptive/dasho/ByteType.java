package com.preemptive.dasho;

import com.preemptive.dasho.BooleanValueType;

public final class ByteType
extends BooleanValueType {
    public static ByteType INSTANCE = new ByteType();

    private ByteType() {
    }

    public String toString() {
        return "B";
    }

    @Override
    public char getTypeChar() {
        return 'B';
    }
}


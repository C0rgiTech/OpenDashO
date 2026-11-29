package com.preemptive.dasho;

import com.preemptive.dasho.BooleanValueType;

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


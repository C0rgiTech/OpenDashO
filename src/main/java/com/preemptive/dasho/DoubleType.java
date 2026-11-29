package com.preemptive.dasho;

import com.preemptive.dasho.CharValueType;

public final class DoubleType
extends CharValueType {
    public static DoubleType INSTANCE = new DoubleType();

    private DoubleType() {
    }

    public String toString() {
        return "D";
    }

    @Override
    public char getTypeChar() {
        return 'D';
    }
}


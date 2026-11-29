package com.preemptive.dasho.bytecode.model;

import com.preemptive.dasho.android.dex.CharValueType;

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

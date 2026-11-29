package com.preemptive.dasho.bytecode.model;

import com.preemptive.dasho.android.dex.CharValueType;

public final class LongType
extends CharValueType {
    public static LongType INSTANCE = new LongType();

    private LongType() {
    }

    public String toString() {
        return "J";
    }

    @Override
    public char getTypeChar() {
        return 'J';
    }
}

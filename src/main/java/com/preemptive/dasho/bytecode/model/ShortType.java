package com.preemptive.dasho.bytecode.model;

import com.preemptive.dasho.android.dex.BooleanValueType;

public final class ShortType
extends BooleanValueType {
    public static ShortType INSTANCE = new ShortType();

    private ShortType() {
    }

    public String toString() {
        return "S";
    }

    @Override
    public char getTypeChar() {
        return 'S';
    }
}

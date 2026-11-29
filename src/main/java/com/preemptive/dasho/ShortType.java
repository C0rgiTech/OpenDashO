package com.preemptive.dasho;

import com.preemptive.dasho.BooleanValueType;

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


package com.preemptive.dasho.bytecode.model;

import com.preemptive.dasho.android.dex.BooleanValueType;

public final class CharType
extends BooleanValueType {
    public static CharType INSTANCE = new CharType();

    private CharType() {
    }

    public String toString() {
        return "C";
    }

    @Override
    public char getTypeChar() {
        return 'C';
    }
}

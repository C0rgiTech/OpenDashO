package com.preemptive.dasho.bytecode.model;

import com.preemptive.dasho.android.dex.BooleanValueType;

public final class ReturnAddressType
extends BooleanValueType {
    public static final ReturnAddressType INSTANCE = new ReturnAddressType();

    private ReturnAddressType() {
    }

    public String toString() {
        return "<address>";
    }

    @Override
    public char getTypeChar() {
        return 'U';
    }
}

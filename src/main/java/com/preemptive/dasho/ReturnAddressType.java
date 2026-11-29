package com.preemptive.dasho;

import com.preemptive.dasho.BooleanValueType;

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


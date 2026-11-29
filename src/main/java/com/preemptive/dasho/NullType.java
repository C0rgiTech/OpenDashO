package com.preemptive.dasho;

import com.preemptive.dasho.CharNode;

public final class NullType
extends CharNode {
    public static final NullType INSTANCE = new NullType();

    private NullType() {
    }

    public String toString() {
        return "<null>";
    }

    @Override
    public char getTypeChar() {
        return 'N';
    }
}


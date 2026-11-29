package com.preemptive.dasho;

import com.preemptive.dasho.AsmType;
import com.preemptive.dasho.CharNode;
import com.preemptive.dasho.StringUtils;

public final class StackValueArray
extends CharNode {
    private final AsmType componentType;
    private final int count;

    public StackValueArray(int param1, AsmType param2) {
        assert (param2 != null);
        this.componentType = param2;
        if (param1 <= 0) throw new AssertionError();
        if (param1 > 255) {
            throw new AssertionError();
        }
        this.count = param1;
    }

    public String toString() {
        return StringUtils.repeat('[', this.count) + this.componentType.toString();
    }

    @Override
    public char getTypeChar() {
        return '[';
    }
}


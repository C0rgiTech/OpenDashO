package com.preemptive.dasho;

import com.preemptive.dasho.AsmType;

public final class VoidType
extends AsmType {
    public static VoidType INSTANCE = new VoidType();

    private VoidType() {
    }

    @Override
    public int getSortCode() {
        return 0;
    }

    public String toString() {
        return "V";
    }

    @Override
    public char getTypeChar() {
        return 'V';
    }
}


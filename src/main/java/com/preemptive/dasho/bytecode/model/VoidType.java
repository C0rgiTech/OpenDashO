package com.preemptive.dasho.bytecode.model;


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

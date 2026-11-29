package com.preemptive.dasho.bytecode.attributes;

public interface LengthWindow {
    public int getStartPc();

    public int getLength();

    public void setRange(int var1, int var2);
}

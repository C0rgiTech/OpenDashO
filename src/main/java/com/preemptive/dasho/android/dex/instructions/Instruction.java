package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.android.dex.Opcode;

public interface Instruction {
    public Opcode getOpcode();

    public int getSize();
}

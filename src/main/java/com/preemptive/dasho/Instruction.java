package com.preemptive.dasho;

import com.preemptive.dasho.Opcode;

public interface Instruction {
    public Opcode getOpcode();

    public int getSize();
}


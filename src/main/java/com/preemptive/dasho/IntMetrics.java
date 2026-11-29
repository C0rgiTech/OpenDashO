package com.preemptive.dasho;

import com.preemptive.dasho.DualRegisterInstruction;

public interface IntMetrics
extends DualRegisterInstruction {
    public int getSecondOperand();

    public int getThirdOperand();

    public int getFourthOperand();

    public int getFifthOperand();

    public int getSixthOperand();
}


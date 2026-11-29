package com.preemptive.dasho.android.dex.instructions;


public interface IntMetrics
extends DualRegisterInstruction {
    public int getSecondOperand();

    public int getThirdOperand();

    public int getFourthOperand();

    public int getFifthOperand();

    public int getSixthOperand();
}

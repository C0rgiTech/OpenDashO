package com.preemptive.dasho;

import com.preemptive.dasho.DebugItem2;
import com.preemptive.dasho.VariableNameInfo;

public interface InstructionDebugItem
extends DebugItem2,
VariableNameInfo {
    public int getInstructionOffset();
}


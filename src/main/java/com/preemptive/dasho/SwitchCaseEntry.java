package com.preemptive.dasho;

import com.preemptive.dasho.LabelInstruction;
import com.preemptive.dasho.NonNull;

public class SwitchCaseEntry {
    public final int key;
    @NonNull
    public final LabelInstruction targetLabel;

    public SwitchCaseEntry(int param1, @NonNull LabelInstruction param2) {
        this.key = param1;
        this.targetLabel = param2;
    }
}


package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.android.dex.LabelInstruction;
import com.preemptive.dasho.annotations.NonNull;

public class SwitchCaseEntry {
    public final int key;
    @NonNull
    public final LabelInstruction targetLabel;

    public SwitchCaseEntry(int param1, @NonNull LabelInstruction param2) {
        this.key = param1;
        this.targetLabel = param2;
    }
}

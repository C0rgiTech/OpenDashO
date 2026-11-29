package com.preemptive.dasho.bytecode.model;

import com.preemptive.dasho.android.dex.LabelInstruction;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.SectionSpan;
import com.preemptive.dasho.android.dex.instructions.SourceRangeInfo;

public class SourcePosition
implements SectionSpan {
    @NonNull
    public SourceRangeInfo sourcePosition;
    private final int lineNumber;
    @NonNull
    private final LabelInstruction columnNumber;

    public SourcePosition(@NonNull SourceRangeInfo param1, int param2, @NonNull LabelInstruction param3) {
        this.sourcePosition = param1;
        this.lineNumber = param2;
        this.columnNumber = param3;
    }

    @Override
    public int getLabelIndex() {
        return this.lineNumber;
    }

    @Override
    public int getColumnOffset() {
        return this.columnNumber.getOffset() - this.sourcePosition.getStartPosition().getKey();
    }
}

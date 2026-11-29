package com.preemptive.dasho;

import com.preemptive.dasho.DebugItemReader;
import com.preemptive.dasho.LineNumberDebugItem3;
import com.preemptive.dasho.NonNull;

public class LineNumberDebugItem
extends DebugItemReader
implements LineNumberDebugItem3 {
    public final int lineNumber;

    public LineNumberDebugItem(int param1, int param2) {
        super(param1);
        this.lineNumber = param2;
    }

    @NonNull
    public static LineNumberDebugItem createb11(@NonNull LineNumberDebugItem3 param0) {
        if (param0 instanceof LineNumberDebugItem) {
            return (LineNumberDebugItem)param0;
        }
        return new LineNumberDebugItem(param0.getCodeAddress(), param0.getLineNumber());
    }

    @Override
    public int getLineNumber() {
        return this.lineNumber;
    }

    @Override
    public int getDebugItemType() {
        return 10;
    }
}


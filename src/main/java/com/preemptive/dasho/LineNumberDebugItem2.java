package com.preemptive.dasho;

import com.preemptive.dasho.BuilderDebugItem;
import com.preemptive.dasho.LineNumberDebugItem3;

public class LineNumberDebugItem2
extends BuilderDebugItem
implements LineNumberDebugItem3 {
    private final int lineNumber;

    public LineNumberDebugItem2(int param1) {
        this.lineNumber = param1;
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


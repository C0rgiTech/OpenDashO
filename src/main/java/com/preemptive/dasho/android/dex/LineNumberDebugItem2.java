package com.preemptive.dasho.android.dex;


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

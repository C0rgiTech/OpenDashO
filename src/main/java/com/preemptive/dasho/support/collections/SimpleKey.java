package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.support.logging.ParseErrorLocation;

public final class SimpleKey {
    private int tokenNumber;
    private boolean required;
    private int index;
    private int line;
    private int column;
    private ParseErrorLocation errorLocation;

    public SimpleKey(int param1, boolean param2, int param3, int param4, int param5, ParseErrorLocation param6) {
        this.tokenNumber = param1;
        this.required = param2;
        this.index = param3;
        this.line = param4;
        this.column = param5;
        this.errorLocation = param6;
    }

    public int getTokenNumber() {
        return this.tokenNumber;
    }

    public int getIndex() {
        return this.column;
    }

    public ParseErrorLocation getErrorLocation() {
        return this.errorLocation;
    }

    public int getLine() {
        return this.index;
    }

    public int getColumn() {
        return this.line;
    }

    public boolean isRequired() {
        return this.required;
    }

    public String toString() {
        return "SimpleKey - tokenNumber=" + this.tokenNumber + " required=" + this.required + " index=" + this.index + " line=" + this.line + " column=" + this.column;
    }
}

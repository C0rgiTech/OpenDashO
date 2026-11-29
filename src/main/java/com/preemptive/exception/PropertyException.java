package com.preemptive.exception;

import java.io.PrintStream;

public final class PropertyException
extends RuntimeException {
    private final int lineNumber;
    private final String source;

    public PropertyException(String param1, int param2, String param3) {
        super(param1);
        if (param3 == null) {
            throw new IllegalArgumentException("source cannot be null");
        }
        this.lineNumber = param2;
        this.source = param3;
    }

    public PropertyException(Exception param1, int param2, String param3) {
        this(param1, param1.getLocalizedMessage(), param2, param3);
    }

    public PropertyException(Exception param1, String param2, int param3, String param4) {
        super(param2, param1);
        if (param4 == null) {
            throw new IllegalArgumentException("source cannot be null");
        }
        this.lineNumber = param3;
        this.source = param4;
    }

    @Override
    public String getMessage() {
        return super.getMessage() + " at position " + (this.lineNumber + 1) + " in \"" + this.source + "\"";
    }

    public void printTo(PrintStream param1) {
        if (param1 == null) {
            throw new IllegalArgumentException("out cannot be null");
        }
        param1.println(this.source);
        int v2 = 0;
        while (true) {
            if (v2 >= this.lineNumber) {
                param1.println('^');
                param1.println(super.getMessage());
                return;
            }
            param1.print(this.source.charAt(v2) == '\t' ? (char)'\t' : ' ');
            ++v2;
        }
    }
}


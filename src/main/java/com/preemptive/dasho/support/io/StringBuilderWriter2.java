package com.preemptive.dasho.support.io;

import java.io.Serializable;
import java.io.Writer;

public class StringBuilderWriter2
extends Writer
implements Serializable {
    private static final long serialVersionUID = -146927496096066153L;
    private final StringBuilder builder = new StringBuilder();

    @Override
    public Writer append(char param1) {
        this.builder.append(param1);
        return this;
    }

    @Override
    public Writer append(CharSequence param1) {
        this.builder.append(param1);
        return this;
    }

    @Override
    public Writer append(CharSequence param1, int param2, int param3) {
        this.builder.append(param1, param2, param3);
        return this;
    }

    @Override
    public void close() {
    }

    @Override
    public void flush() {
    }

    @Override
    public void write(String param1) {
        if (param1 != null) {
            this.builder.append(param1);
        }
    }

    @Override
    public void write(char[] param1, int param2, int param3) {
        if (param1 != null) {
            this.builder.append(param1, param2, param3);
        }
    }

    public String toString() {
        return this.builder.toString();
    }
}

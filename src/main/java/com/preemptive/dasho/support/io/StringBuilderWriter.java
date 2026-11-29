package com.preemptive.dasho.support.io;

import com.preemptive.dasho.bytecode.constantpool.Utf8Encoder;

public class StringBuilderWriter
extends Utf8Encoder {
    public final StringBuilder buffer;

    public StringBuilderWriter() {
        super(new StringBuilder());
        this.buffer = (StringBuilder)this.byteIndex;
    }

    public StringBuilderWriter(int param1) {
        super(new StringBuilder(param1));
        this.buffer = (StringBuilder)this.byteIndex;
    }

    public int length() {
        return this.buffer.length();
    }

    @Override
    public void reset() {
        super.reset();
        this.buffer.setLength(0);
    }

    public String toString() {
        this.startSequence();
        return this.buffer.toString();
    }
}

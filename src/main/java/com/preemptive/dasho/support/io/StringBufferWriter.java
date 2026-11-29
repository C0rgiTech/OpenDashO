package com.preemptive.dasho.support.io;

import com.preemptive.dasho.bytecode.constantpool.Utf8Encoder;

public class StringBufferWriter
extends Utf8Encoder {
    public final StringBuffer buffer;

    public StringBufferWriter() {
        super(new StringBuffer());
        this.buffer = (StringBuffer)this.byteIndex;
    }

    public StringBufferWriter(int param1) {
        super(new StringBuffer(param1));
        this.buffer = (StringBuffer)this.byteIndex;
    }

    @Override
    public void reset() {
        super.reset();
        this.buffer.setLength(0);
    }

    public StringBuffer getBuffer() {
        this.startSequence();
        return this.buffer;
    }

    public String toString() {
        this.startSequence();
        return this.buffer.toString();
    }
}

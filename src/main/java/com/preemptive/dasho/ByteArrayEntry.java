package com.preemptive.dasho;

import com.preemptive.dasho.ClassFileAttribute;
import com.preemptive.dasho.ConstantPool;
import com.preemptive.dasho.Utf8Constant2;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public final class ByteArrayEntry
extends ClassFileAttribute {
    private final byte[] data;

    public ByteArrayEntry(Utf8Constant2 param1, int param2, DataInput param3) throws IOException {
        super(param1, param2);
        if (param2 > 0) {
            this.data = new byte[param2];
            param3.readFully(this.data);
            return;
        }
        this.data = null;
    }

    @Override
    public void write(DataOutput param1, ConstantPool param2) throws IOException {
        super.write(param1, param2);
        if (this.data != null) {
            param1.write(this.data);
        }
    }
}


package com.preemptive.dasho;

import com.preemptive.dasho.ClassFileAttribute;
import com.preemptive.dasho.ConstantPool;
import com.preemptive.dasho.Utf8Constant2;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public final class DiscardedByteArrayEntry
extends ClassFileAttribute {
    public DiscardedByteArrayEntry(Utf8Constant2 param1, int param2, DataInput param3) throws IOException {
        super(param1, param2);
        if (param2 > 0) {
            byte[] v4 = new byte[param2];
            param3.readFully(v4);
        }
    }

    @Override
    public void write(DataOutput param1, ConstantPool param2) {
    }
}


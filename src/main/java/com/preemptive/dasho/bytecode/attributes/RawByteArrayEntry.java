package com.preemptive.dasho.bytecode.attributes;

import com.preemptive.dasho.bytecode.constantpool.ConstantPool;
import com.preemptive.dasho.bytecode.constantpool.Utf8Constant2;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public final class RawByteArrayEntry
extends ClassFileAttribute {
    private final byte[] data;

    public RawByteArrayEntry(Utf8Constant2 param1, int param2, DataInput param3) throws IOException {
        super(param1, param2);
        this.data = new byte[param2];
        param3.readFully(this.data);
    }

    @Override
    public void write(DataOutput param1, ConstantPool param2) throws IOException {
        super.write(param1, param2);
        param1.write(this.data);
    }
}

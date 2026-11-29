package com.preemptive.dasho.bytecode.attributes;

import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.support.collections.CompactMap;
import com.preemptive.dasho.bytecode.constantpool.ConstantPool;
import com.preemptive.dasho.bytecode.constantpool.Utf8Constant2;
import java.io.DataOutput;
import java.io.IOException;

public final class EmptyByteArrayEntry
extends ClassFileAttribute {
    public EmptyByteArrayEntry(String param1) {
        super(Utf8Constant2.intern(param1), 0);
    }

    @Override
    public void write(DataOutput param1, ConstantPool param2) throws IOException {
        super.write(param1, param2);
    }

    @Override
    public void accept(ClassRepository param1, CompactMap param2) {
        if (this.isResolved()) {
            super.accept(param1, param2);
        }
    }
}

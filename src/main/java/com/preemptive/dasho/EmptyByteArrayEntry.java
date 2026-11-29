package com.preemptive.dasho;

import com.preemptive.dasho.ClassFileAttribute;
import com.preemptive.dasho.ClassRepository;
import com.preemptive.dasho.CompactMap;
import com.preemptive.dasho.ConstantPool;
import com.preemptive.dasho.Utf8Constant2;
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


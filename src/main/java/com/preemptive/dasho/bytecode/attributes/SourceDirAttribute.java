package com.preemptive.dasho.bytecode.attributes;

import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.support.collections.CompactMap;
import com.preemptive.dasho.bytecode.constantpool.ConstantPool;
import com.preemptive.dasho.bytecode.constantpool.Utf8Constant2;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public final class SourceDirAttribute
extends ClassFileAttribute {
    private final Utf8Constant2 sourceDirRef;

    public SourceDirAttribute(Utf8Constant2 param1, int param2, DataInput param3, ConstantPool param4) throws IOException {
        super(param1, param2);
        this.sourceDirRef = (Utf8Constant2)param4.getEntry(param3.readUnsignedShort());
    }

    @Override
    public void write(DataOutput param1, ConstantPool param2) throws IOException {
        super.write(param1, param2);
        param1.writeShort(this.sourceDirRef.getIndex());
    }

    @Override
    public void accept(ClassRepository param1, CompactMap param2) {
        if (this.isResolved()) {
            super.accept(param1, param2);
            this.sourceDirRef.accept(param1, param2);
        }
    }

    @Override
    public String getName() {
        return "SourceDir";
    }
}

package com.preemptive.dasho.bytecode.attributes;

import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.support.collections.CompactMap;
import com.preemptive.dasho.bytecode.constantpool.ConstantPool;
import com.preemptive.dasho.bytecode.constantpool.Utf8Constant2;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public final class SourceFileAttribute
extends ClassFileAttribute {
    private Utf8Constant2 sourceFile;

    public SourceFileAttribute(String param1) {
        super(Utf8Constant2.intern("SourceFile"), 2);
        this.setSourceFile(param1);
    }

    public SourceFileAttribute(Utf8Constant2 param1, int param2, DataInput param3, ConstantPool param4) throws IOException {
        super(param1, param2);
        assert (param2 == 2);
        this.sourceFile = (Utf8Constant2)param4.getEntry(param3.readUnsignedShort());
    }

    public void setSourceFile(String param1) {
        this.sourceFile = Utf8Constant2.intern(param1);
    }

    @Override
    public void write(DataOutput param1, ConstantPool param2) throws IOException {
        super.write(param1, param2);
        param1.writeShort(this.sourceFile.getIndex());
    }

    @Override
    public void accept(ClassRepository param1, CompactMap param2) {
        if (this.isResolved()) {
            super.accept(param1, param2);
            this.sourceFile.accept(param1, param2);
        }
    }
}

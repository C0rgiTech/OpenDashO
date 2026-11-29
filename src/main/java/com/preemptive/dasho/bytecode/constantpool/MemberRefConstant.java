package com.preemptive.dasho.bytecode.constantpool;

import com.preemptive.dasho.bytecode.attributes.ClassFileAttribute;
import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.support.collections.CompactMap;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public final class MemberRefConstant
extends ClassFileAttribute {
    public ConstantPoolItem nameAndType;

    public MemberRefConstant(Utf8Constant2 param1, int param2, DataInput param3, ConstantPool param4) throws IOException {
        super(param1, param2);
        this.nameAndType = param4.getEntry(param3.readUnsignedShort());
    }

    @Override
    public void write(DataOutput param1, ConstantPool param2) throws IOException {
        super.write(param1, param2);
        param1.writeShort(this.nameAndType.getIndex());
    }

    @Override
    public void accept(ClassRepository param1, CompactMap param2) {
        if (this.isResolved()) {
            super.accept(param1, param2);
            this.nameAndType.accept(param1, param2);
        }
    }

    public String toString() {
        return "ConstantValue";
    }
}

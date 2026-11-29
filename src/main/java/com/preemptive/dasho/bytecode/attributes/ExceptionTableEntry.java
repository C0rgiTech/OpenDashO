package com.preemptive.dasho.bytecode.attributes;

import com.preemptive.dasho.bytecode.constantpool.ClassConstant2;
import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.support.collections.CompactMap;
import com.preemptive.dasho.bytecode.constantpool.ConstantPool;
import com.preemptive.dasho.bytecode.constantpool.ConstantPoolItem;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public class ExceptionTableEntry {
    private int classIndex;
    private int protoIndex;
    private int nameIndex;
    private Object reference;

    public ExceptionTableEntry(DataInput param1, ConstantPool param2) throws IOException {
        this.classIndex = param1.readUnsignedShort();
        this.protoIndex = param1.readUnsignedShort();
        this.nameIndex = param1.readUnsignedShort();
        int v3 = param1.readUnsignedShort();
        this.reference = v3 != 0 ? param2.getEntry(v3) : null;
    }

    public ExceptionTableEntry(ClassInfo param1) {
        this.classIndex = -1;
        this.protoIndex = -1;
        this.nameIndex = -1;
        this.reference = param1;
    }

    public int getClassIndex() {
        return this.classIndex;
    }

    public int getProtoIndex() {
        return this.protoIndex;
    }

    public int getNameIndex() {
        return this.nameIndex;
    }

    public String getName() {
        if (this.reference instanceof ClassConstant2) {
            return ((ClassConstant2)this.reference).getClassName();
        }
        if (!(this.reference instanceof ClassInfo)) {
            return null;
        }
        return ((ClassInfo)this.reference).getSimpleName();
    }

    public void setPosition(int param1, int param2, int param3) {
        assert (param1 >= 0 && param2 >= 0 && param3 >= 0 && param1 < param2);
        this.classIndex = param1;
        this.protoIndex = param2;
        this.nameIndex = param3;
    }

    public String toString() {
        return super.toString() + "[ " + this.classIndex + ", " + this.protoIndex + ", " + this.nameIndex + ", " + this.getName() + " ]";
    }

    public void writeTo(DataOutput param1) throws IOException {
        param1.writeShort(this.classIndex);
        param1.writeShort(this.protoIndex);
        param1.writeShort(this.nameIndex);
        if (this.reference != null) {
            if (this.reference instanceof ClassInfo) {
                this.reference = ((ClassInfo)this.reference).getConstantPool();
            }
            param1.writeShort(((ClassConstant2)this.reference).getIndex());
            return;
        }
        param1.writeShort(0);
    }

    public void internReferences(ClassRepository param1, CompactMap param2) {
        if (this.reference != null) {
            ConstantPoolItem v3 = this.reference instanceof ClassInfo ? ((ClassInfo)this.reference).getConstantPool() : (ConstantPoolItem)this.reference;
            v3.accept(param1, param2);
        }
    }

    public void resolveReference(ClassRepository param1) {
        if (!(this.reference instanceof ClassConstant2)) return;
        String v2 = ((ClassConstant2)this.reference).getClassName();
        if (!param1.hasClass(v2)) return;
        try {
            this.reference = param1.findClass(v2);
            return;
        }
        catch (Exception exception) {
            return;
        }
    }
}

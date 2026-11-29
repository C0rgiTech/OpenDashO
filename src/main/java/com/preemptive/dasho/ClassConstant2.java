package com.preemptive.dasho;

import com.preemptive.dasho.ClassName;
import com.preemptive.dasho.ClassRepository;
import com.preemptive.dasho.CompactMap;
import com.preemptive.dasho.ConstantPool;
import com.preemptive.dasho.ConstantPoolItem;
import com.preemptive.dasho.Utf8Constant2;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public final class ClassConstant2
extends ConstantPoolItem {
    private int nameIndex;
    private Utf8Constant2 name;

    public int hashCode() {
        return this.name.hashCode();
    }

    public boolean equals(Object param1) {
        return param1 instanceof ClassConstant2 && this.name.equals(((ClassConstant2)param1).getUtf8Constant());
    }

    public Utf8Constant2 getUtf8Constant() {
        return this.name;
    }

    public ClassConstant2(ConstantPoolItem param1) {
        this.name = (Utf8Constant2)param1;
    }

    public ClassConstant2(DataInput param1) throws IOException {
        this.nameIndex = param1.readUnsignedShort();
    }

    @Override
    public void resolve(ConstantPool param1) {
        this.name = (Utf8Constant2)param1.getEntry(this.nameIndex);
    }

    @Override
    public void write(DataOutput param1) throws IOException {
        param1.writeByte(7);
        // NOTE(deobf): route child slots through the pool currently being written
        param1.writeShort(ConstantPool.slotOf(this.name));
    }

    public boolean isArrayType() {
        return this.name.getValue().charAt(0) == '[';
    }

    public String getElementTypeName() {
        String v1 = this.name.getValue();
        if (v1.charAt(0) != '[') {
            return null;
        }
        int v2 = 0;
        while (v1.charAt(v2) == '[') {
            ++v2;
        }
        return v1.substring(v2);
    }

    @Override
    public void accept(ClassRepository param1, CompactMap param2) {
        super.accept(param1, param2);
        this.name.accept(param1, param2);
    }

    public String getClassName() {
        return this.name.getValue();
    }

    public ClassName toClassRef() {
        return new ClassName(this.getClassName());
    }

    @Override
    public byte getTag() {
        return 7;
    }

    @Override
    public String getConstantTypeName2() {
        return "Class";
    }

    @Override
    public String getSuffix() {
        return String.format("#%d", this.name.getIndex());
    }

    @Override
    public String formatValue() {
        return this.getClassName();
    }
}


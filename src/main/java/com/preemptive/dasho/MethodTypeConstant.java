package com.preemptive.dasho;

import com.preemptive.dasho.ClassRepository;
import com.preemptive.dasho.CompactMap;
import com.preemptive.dasho.ConstantPool;
import com.preemptive.dasho.ConstantPoolItem;
import com.preemptive.dasho.Utf8Constant2;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public class MethodTypeConstant
extends ConstantPoolItem {
    private Utf8Constant2 descriptor;
    private int descriptorIndex;

    public Utf8Constant2 getDescriptorReference() {
        return this.descriptor;
    }

    public String getDescriptor() {
        return this.descriptor.getValue();
    }

    public MethodTypeConstant(ConstantPoolItem param1) {
        this.descriptor = (Utf8Constant2)param1;
    }

    public MethodTypeConstant(DataInput param1) throws IOException {
        this.descriptorIndex = param1.readUnsignedShort();
    }

    public int hashCode() {
        return this.descriptor.hashCode();
    }

    public boolean equals(Object param1) {
        if (!(param1 instanceof MethodTypeConstant)) {
            return false;
        }
        MethodTypeConstant v2 = (MethodTypeConstant)param1;
        return this.descriptor.equals(v2.getDescriptorReference());
    }

    @Override
    public void resolve(ConstantPool param1) {
        this.descriptor = (Utf8Constant2)param1.getEntry(this.descriptorIndex);
    }

    @Override
    public void write(DataOutput param1) throws IOException {
        param1.writeByte(16);
        // NOTE(deobf): route child slots through the pool currently being written
        param1.writeShort(ConstantPool.slotOf(this.getDescriptorReference()));
    }

    @Override
    public void accept(ClassRepository param1, CompactMap param2) {
        super.accept(param1, param2);
        this.descriptor.accept(param1, param2);
    }

    @Override
    public byte getTag() {
        return 16;
    }

    @Override
    public String getConstantTypeName2() {
        return "MethodType";
    }

    @Override
    public String getSuffix() {
        return String.format("#%d", this.descriptor.getIndex());
    }

    @Override
    public String formatValue() {
        return this.descriptor.getValue();
    }
}


package com.preemptive.dasho;

import com.preemptive.dasho.ClassRepository;
import com.preemptive.dasho.CompactMap;
import com.preemptive.dasho.ConstantPool;
import com.preemptive.dasho.ConstantPoolItem;
import com.preemptive.dasho.Utf8Constant2;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public class NameAndTypeConstant
extends ConstantPoolItem {
    private int nameIndex;
    private int descriptorIndex;
    private Utf8Constant2 nameRef;
    private Utf8Constant2 descriptorRef;

    public NameAndTypeConstant(Utf8Constant2 param1, Utf8Constant2 param2) {
        this.nameRef = param1;
        this.descriptorRef = param2;
    }

    public NameAndTypeConstant(DataInput param1) throws IOException {
        this.nameIndex = param1.readUnsignedShort();
        this.descriptorIndex = param1.readUnsignedShort();
    }

    public boolean equals(Object param1) {
        if (param1 == this) {
            return true;
        }
        if (!(param1 instanceof NameAndTypeConstant)) {
            return false;
        }
        NameAndTypeConstant v2 = (NameAndTypeConstant)param1;
        if (!this.getDescriptorRef().equals(v2.getDescriptorRef())) return false;
        if (!this.getDescriptor().equals(v2.getDescriptor())) return false;
        return true;
    }

    public int hashCode() {
        return this.getDescriptorRef().hashCode() * this.getDescriptor().hashCode();
    }

    public Utf8Constant2 getDescriptorRef() {
        return this.nameRef;
    }

    public Utf8Constant2 getDescriptor() {
        return this.descriptorRef;
    }

    public String getKey() {
        return this.getDescriptorRef().getValue();
    }

    public String getDisplayName() {
        return this.getDescriptor().getValue();
    }

    @Override
    public void resolve(ConstantPool param1) {
        this.nameRef = (Utf8Constant2)param1.getEntry(this.nameIndex);
        this.descriptorRef = (Utf8Constant2)param1.getEntry(this.descriptorIndex);
        NameAndTypeConstant nameAndTypeConstant = this;
        nameAndTypeConstant.descriptorIndex = -1;
        nameAndTypeConstant.nameIndex = -1;
    }

    @Override
    public void write(DataOutput param1) throws IOException {
        param1.writeByte(12);
        // NOTE(deobf): route child slots through the pool currently being written
        param1.writeShort(ConstantPool.slotOf(this.getDescriptorRef()));
        param1.writeShort(ConstantPool.slotOf(this.getDescriptor()));
    }

    @Override
    public void accept(ClassRepository param1, CompactMap param2) {
        super.accept(param1, param2);
        this.getDescriptorRef().accept(param1, param2);
        this.getDescriptor().accept(param1, param2);
    }

    @Override
    public byte getTag() {
        return 12;
    }

    @Override
    public String getConstantTypeName2() {
        return "NameAndType";
    }

    @Override
    public String getSuffix() {
        return String.format("#%d:#%d", this.getDescriptorRef().getIndex(), this.getDescriptor().getIndex());
    }

    @Override
    public String formatValue() {
        return String.format("%s:%s", this.getDescriptorRef().getValue(), this.getDescriptor().getValue());
    }
}


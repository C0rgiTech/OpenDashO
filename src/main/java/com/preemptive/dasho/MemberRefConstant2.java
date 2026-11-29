package com.preemptive.dasho;

import com.preemptive.dasho.ClassConstant2;
import com.preemptive.dasho.ClassDataProvider;
import com.preemptive.dasho.ClassRepository;
import com.preemptive.dasho.CompactMap;
import com.preemptive.dasho.ConstantPool;
import com.preemptive.dasho.NameAndTypeConstant;
import com.preemptive.dasho.ProxyMemberRefConstant;
import com.preemptive.dasho.RefConstant;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public abstract class MemberRefConstant2
extends RefConstant
implements ClassDataProvider {
    public ClassConstant2 classReference;

    public MemberRefConstant2() {
    }

    public MemberRefConstant2(DataInput param1) throws IOException {
        super(param1);
    }

    @Override
    public int hashCode() {
        return this.getClassReference().hashCode() * this.nameAndType.hashCode();
    }

    @Override
    public boolean equals(Object param1) {
        if (!(param1 instanceof MemberRefConstant2)) {
            return false;
        }
        if (param1 instanceof ProxyMemberRefConstant) {
            return false;
        }
        MemberRefConstant2 v2 = (MemberRefConstant2)param1;
        if (this == v2) return true;
        if (!this.getClassReference().equals(v2.getClassReference())) return false;
        if (!this.nameAndType.equals(v2.nameAndType)) return false;
        return true;
    }

    @Override
    public void write(DataOutput param1) throws IOException {
        param1.writeByte(this.getTag());
        // NOTE(deobf): route child slots through the pool currently being written
        param1.writeShort(ConstantPool.slotOf(this.getClassReference()));
        param1.writeShort(ConstantPool.slotOf(this.getNameAndType()));
    }

    @Override
    public void resolve(ConstantPool param1) {
        this.setClassReference((ClassConstant2)param1.getEntry(this.classIndex));
        this.setNameAndType((NameAndTypeConstant)param1.getEntry(this.nameAndTypeIndex));
        this.classIndex = -1;
        this.nameAndTypeIndex = -1;
    }

    @Override
    public void accept(ClassRepository param1, CompactMap param2) {
        super.accept(param1, param2);
        this.getClassReference().accept(param1, param2);
    }

    @Override
    public String formatValue() {
        return String.format("%s.%s:%s", this.getClassReference().getClassName(), this.nameAndType.getDescriptorRef().getValue(), this.nameAndType.getDescriptor().getValue());
    }
}


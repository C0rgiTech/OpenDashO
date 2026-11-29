package com.preemptive.dasho;

import com.preemptive.dasho.ClassConstant2;
import com.preemptive.dasho.ClassDataProvider;
import com.preemptive.dasho.ClassRepository;
import com.preemptive.dasho.CompactMap;
import com.preemptive.dasho.ConstantPool;
import com.preemptive.dasho.ConstantPoolItem;
import com.preemptive.dasho.NameAndTypeConstant;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public abstract class RefConstant
extends ConstantPoolItem
implements ClassDataProvider {
    public int classIndex;
    public int nameAndTypeIndex;
    public NameAndTypeConstant nameAndType;

    public RefConstant() {
        this.classIndex = -1;
        this.nameAndTypeIndex = -1;
    }

    public RefConstant(DataInput param1) throws IOException {
        this.classIndex = param1.readUnsignedShort();
        this.nameAndTypeIndex = param1.readUnsignedShort();
    }

    public abstract int hashCode();

    public abstract boolean equals(Object var1);

    @Override
    public final RefConstant getClassData() {
        return this;
    }

    public final String getClassName() {
        return this.getClassReference().getClassName();
    }

    @Override
    public abstract void write(DataOutput var1) throws IOException;

    @Override
    public abstract void resolve(ConstantPool var1);

    @Override
    public void accept(ClassRepository param1, CompactMap param2) {
        super.accept(param1, param2);
        this.getNameAndType().accept(param1, param2);
    }

    public abstract ClassConstant2 getClassReference();

    public abstract NameAndTypeConstant getNameAndType();

    public abstract void setClassReference(ClassConstant2 var1);

    public abstract void setNameAndType(NameAndTypeConstant var1);

    @Override
    public String getSuffix() {
        return String.format("#%d:#%d", this.getClassReference().getIndex(), this.nameAndType.getIndex());
    }
}


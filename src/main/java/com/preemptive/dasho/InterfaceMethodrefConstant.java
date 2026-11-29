package com.preemptive.dasho;

import com.preemptive.dasho.ClassConstant2;
import com.preemptive.dasho.MemberRefConstant2;
import com.preemptive.dasho.NameAndTypeConstant;
import java.io.DataInput;
import java.io.IOException;

public final class InterfaceMethodrefConstant
extends MemberRefConstant2 {
    public InterfaceMethodrefConstant(DataInput param1) throws IOException {
        super(param1);
    }

    public InterfaceMethodrefConstant(ClassConstant2 param1, NameAndTypeConstant param2) {
        this.classReference = param1;
        this.nameAndType = param2;
    }

    @Override
    public ClassConstant2 getClassReference() {
        return this.classReference;
    }

    @Override
    public NameAndTypeConstant getNameAndType() {
        return this.nameAndType;
    }

    @Override
    public void setClassReference(ClassConstant2 param1) {
        assert (param1 != null);
        this.classReference = param1;
    }

    @Override
    public void setNameAndType(NameAndTypeConstant param1) {
        assert (param1 != null);
        this.nameAndType = param1;
    }

    @Override
    public byte getTag() {
        return 11;
    }

    @Override
    public String getConstantTypeName2() {
        return "InterfaceMethodref";
    }
}


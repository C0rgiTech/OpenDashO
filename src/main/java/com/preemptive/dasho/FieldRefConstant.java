package com.preemptive.dasho;

import com.preemptive.dasho.AbstractMemberInfo;
import com.preemptive.dasho.BytecodeMethodModel;
import com.preemptive.dasho.ClassInfo;
import com.preemptive.dasho.ProxyMemberRefConstant;

public class FieldRefConstant
extends ProxyMemberRefConstant {
    private final BytecodeMethodModel fieldReference;

    public FieldRefConstant(ClassInfo param1, AbstractMemberInfo param2, BytecodeMethodModel param3) {
        super(param1, param2);
        this.fieldReference = param3;
    }

    @Override
    public byte getTag() {
        return 9;
    }

    @Override
    public String getConstantTypeName() {
        return "Fieldref";
    }

    public BytecodeMethodModel getFieldReference() {
        return this.fieldReference;
    }
}


package com.preemptive.dasho.bytecode.constantpool;

import com.preemptive.dasho.bytecode.model.AbstractMemberInfo;
import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;
import com.preemptive.dasho.bytecode.model.ClassInfo;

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

package com.preemptive.dasho.bytecode.constantpool;

import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;
import com.preemptive.dasho.bytecode.model.ClassInfo;

public class MethodRefEntry
extends ProxyMemberRefConstant {
    public MethodRefEntry(ClassInfo param1, BytecodeMethodModel param2) {
        super(param1, param2);
    }

    @Override
    public String getConstantTypeName() {
        if (!this.memberContainer.isInterface()) return "Methodref";
        return "InterfaceMethodref";
    }

    @Override
    public byte getTag() {
        if (!this.memberContainer.isInterface()) return 10;
        return 11;
    }
}

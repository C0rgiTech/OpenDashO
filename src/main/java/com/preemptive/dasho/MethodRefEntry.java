package com.preemptive.dasho;

import com.preemptive.dasho.BytecodeMethodModel;
import com.preemptive.dasho.ClassInfo;
import com.preemptive.dasho.ProxyMemberRefConstant;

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


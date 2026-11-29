package com.preemptive.dasho.bytecode.constantpool;

import com.preemptive.dasho.bytecode.model.AbstractMemberInfo;
import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;
import com.preemptive.dasho.bytecode.model.ProgramMember;
import java.io.DataInput;
import java.io.IOException;

public final class InvokeDynamicEntry2
extends ProgramMember {
    private BytecodeMethodModel methodRef;

    public InvokeDynamicEntry2(DataInput param1) throws IOException {
        super(param1);
    }

    @Override
    public byte getTag() {
        return 18;
    }

    @Override
    public AbstractMemberInfo getMemberReference() {
        return this.methodRef;
    }

    public void setMethodReference(BytecodeMethodModel param1) {
        this.methodRef = param1;
    }

    @Override
    public String getConstantTypeName2() {
        return "InvokeDynamic";
    }
}

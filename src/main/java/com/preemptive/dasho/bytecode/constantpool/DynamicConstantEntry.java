package com.preemptive.dasho.bytecode.constantpool;

import com.preemptive.dasho.bytecode.model.AbstractMemberInfo;
import com.preemptive.dasho.bytecode.model.BytecodeFieldModel;
import com.preemptive.dasho.bytecode.model.ProgramMember;
import java.io.DataInput;
import java.io.IOException;

public final class DynamicConstantEntry
extends ProgramMember {
    private BytecodeFieldModel memberRef;

    public DynamicConstantEntry() {
    }

    public DynamicConstantEntry(DataInput param1) throws IOException {
        super(param1);
    }

    @Override
    public byte getTag() {
        return 17;
    }

    @Override
    public AbstractMemberInfo getMemberReference() {
        return this.memberRef;
    }

    public void setMemberReference(BytecodeFieldModel param1) {
        this.memberRef = param1;
    }

    @Override
    public String getConstantTypeName2() {
        return "Dynamic";
    }
}

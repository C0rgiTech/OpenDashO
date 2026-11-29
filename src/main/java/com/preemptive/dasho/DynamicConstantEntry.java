package com.preemptive.dasho;

import com.preemptive.dasho.AbstractMemberInfo;
import com.preemptive.dasho.ObfuscationRule;
import com.preemptive.dasho.ProgramMember;
import java.io.DataInput;
import java.io.IOException;

public final class DynamicConstantEntry
extends ProgramMember {
    private ObfuscationRule memberRef;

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

    public void setMemberReference(ObfuscationRule param1) {
        this.memberRef = param1;
    }

    @Override
    public String getConstantTypeName2() {
        return "Dynamic";
    }
}


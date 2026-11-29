package com.preemptive.dasho.bytecode.model;

import com.preemptive.dasho.bytecode.constantpool.MemberConstantEntry;
import com.preemptive.dasho.project.rules.TargetCondition;

public final class MethodRefTableRow
extends MemberConstantEntry<BytecodeMethodModel> {
    public MethodRefTableRow(BytecodeMethodModel param1, boolean param2, boolean param3) {
        super(param1, param2, param3);
    }

    @Override
    public TargetCondition.ConditionKind getKind() {
        return TargetCondition.ConditionKind.Method;
    }

    public String toString() {
        return ((BytecodeMethodModel)this.owner).getNameWithPrefix(false);
    }

    @Override
    public int compareTo(TargetCondition param1) {
        int v2 = super.compareTo(param1);
        if (v2 == 0) {
            MethodRefTableRow v3 = (MethodRefTableRow)param1;
            v2 = ((BytecodeMethodModel)this.owner).compareTo((BytecodeMethodModel)v3.owner);
        }
        return v2;
    }
}

package com.preemptive.dasho.bytecode.model;

import com.preemptive.dasho.bytecode.constantpool.MemberConstantEntry;
import com.preemptive.dasho.project.rules.TargetCondition;

public final class FieldRefTableRow
extends MemberConstantEntry<BytecodeFieldModel> {
    public FieldRefTableRow(BytecodeFieldModel param1, boolean param2, boolean param3) {
        super(param1, param2, param3);
    }

    @Override
    public TargetCondition.ConditionKind getKind() {
        return TargetCondition.ConditionKind.Field;
    }

    public String toString() {
        return ((BytecodeFieldModel)this.owner).getName(false);
    }

    @Override
    public int compareTo(TargetCondition param1) {
        int v2 = super.compareTo(param1);
        if (v2 == 0) {
            FieldRefTableRow v3 = (FieldRefTableRow)param1;
            v2 = ((BytecodeFieldModel)this.owner).compareTo((BytecodeFieldModel)v3.owner);
        }
        return v2;
    }
}

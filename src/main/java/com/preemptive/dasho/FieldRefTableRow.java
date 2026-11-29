package com.preemptive.dasho;

import com.preemptive.dasho.MemberConstantEntry;
import com.preemptive.dasho.ObfuscationRule;
import com.preemptive.dasho.TargetCondition;

public final class FieldRefTableRow
extends MemberConstantEntry<ObfuscationRule> {
    public FieldRefTableRow(ObfuscationRule param1, boolean param2, boolean param3) {
        super(param1, param2, param3);
    }

    @Override
    public TargetCondition.ConditionKind getKind() {
        return TargetCondition.ConditionKind.Field;
    }

    public String toString() {
        return ((ObfuscationRule)this.owner).getName(false);
    }

    @Override
    public int compareTo(TargetCondition param1) {
        int v2 = super.compareTo(param1);
        if (v2 == 0) {
            FieldRefTableRow v3 = (FieldRefTableRow)param1;
            v2 = ((ObfuscationRule)this.owner).compareTo((ObfuscationRule)v3.owner);
        }
        return v2;
    }
}


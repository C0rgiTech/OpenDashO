package com.preemptive.dasho;

import com.preemptive.dasho.ClassInfo;
import com.preemptive.dasho.EntryPointType;
import com.preemptive.dasho.TargetCondition;

public final class SpecialClassEntry
extends TargetCondition {
    private final ClassInfo classInfo;
    private final boolean isPrimary;
    private final EntryPointType modifier;

    public SpecialClassEntry(ClassInfo param1, boolean param2, EntryPointType param3) {
        this.classInfo = param1;
        this.isPrimary = param2;
        this.modifier = param3;
    }

    public String toString() {
        return this.modifier.getDescription();
    }

    @Override
    public final ClassInfo getTarget() {
        return this.classInfo;
    }

    @Override
    public int compareTo(TargetCondition param1) {
        int v2 = super.compareTo(param1);
        if (v2 == 0) {
            SpecialClassEntry v3 = (SpecialClassEntry)param1;
            v2 = SpecialClassEntry.booleanValue((boolean)this.isPrimary) - SpecialClassEntry.booleanValue((boolean)v3.isPrimary);
            if (v2 == 0) {
                v2 = this.modifier.getTypeId() - v3.modifier.getTypeId();
            }
        }
        return v2;
    }

    @Override
    public TargetCondition.ConditionKind getKind() {
        return TargetCondition.ConditionKind.Special;
    }
}


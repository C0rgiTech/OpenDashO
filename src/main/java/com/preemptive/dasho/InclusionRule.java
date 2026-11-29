package com.preemptive.dasho;

import com.preemptive.dasho.ClassInfo;
import com.preemptive.dasho.TargetCondition;

public final class InclusionRule
extends TargetCondition {
    private final ClassInfo target;
    private final boolean firstFlag;
    private final boolean secondFlag;
    private final boolean unconditional;

    public InclusionRule(ClassInfo param1, boolean param2, boolean param3, boolean param4) {
        this.target = param1;
        this.firstFlag = param2;
        this.secondFlag = param3;
        this.unconditional = param4;
    }

    @Override
    public final ClassInfo getTarget() {
        return this.target;
    }

    @Override
    public TargetCondition.ConditionKind getKind() {
        TargetCondition.ConditionKind conditionKind;
        if (this.unconditional) {
            conditionKind = TargetCondition.ConditionKind.Unconditional;
            return conditionKind;
        }
        conditionKind = TargetCondition.ConditionKind.Condiational;
        return conditionKind;
    }

    @Override
    public int compareTo(TargetCondition param1) {
        int v2 = super.compareTo(param1);
        if (v2 == 0) {
            InclusionRule v3 = (InclusionRule)param1;
            v2 = InclusionRule.booleanValue((boolean)this.firstFlag) - InclusionRule.booleanValue((boolean)v3.firstFlag);
            if (v2 == 0) {
                v2 = InclusionRule.booleanValue((boolean)this.secondFlag) - InclusionRule.booleanValue((boolean)v3.secondFlag);
            }
        }
        return v2;
    }

    public String toString() {
        return this.unconditional ? "All fields/methods" : "Conditionally loaded";
    }
}


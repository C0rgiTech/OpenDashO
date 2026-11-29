package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.bytecode.model.ClassInfo;

public abstract class TargetCondition
implements Comparable<TargetCondition> {
    public abstract ClassInfo getTarget();

    public abstract ConditionKind getKind();

    @Override
    public int compareTo(TargetCondition param1) {
        ClassInfo v3;
        ClassInfo v2 = this.getTarget();
        if (v2 == (v3 = param1.getTarget())) {
            return this.getKind().ordinal() - param1.getKind().ordinal();
        }
        return v2.getSimpleName().compareTo(v3.getSimpleName());
    }

    public static int booleanValue(boolean param0) {
        if (!param0) return 0;
        return 1;
    }

    public static enum ConditionKind {
        Unconditional,
        Library,
        Special,
        Field,
        Method,
        Condiational;

    }
}

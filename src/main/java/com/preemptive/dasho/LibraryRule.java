package com.preemptive.dasho;

import com.preemptive.dasho.ClassInfo;
import com.preemptive.dasho.TargetCondition;

public final class LibraryRule
extends TargetCondition {
    private final ClassInfo library;
    private final boolean classRenameable;
    private final boolean membersRenameable;
    private final int visibilityRank;

    public LibraryRule(ClassInfo param1, int param2, boolean param3, boolean param4) {
        this.library = param1;
        this.classRenameable = param3;
        this.visibilityRank = param2;
        this.membersRenameable = param4;
    }

    @Override
    public final ClassInfo getTarget() {
        return this.library;
    }

    public String toString() {
        StringBuilder v1 = new StringBuilder(this.visibilityRank == 1 ? "Public members" : "Public/protected members");
        if (this.classRenameable) {
            v1.append(", class renameable");
        }
        if (this.membersRenameable) {
            v1.append(", members renameable");
        }
        return v1.toString();
    }

    @Override
    public TargetCondition.ConditionKind getKind() {
        return TargetCondition.ConditionKind.Library;
    }

    @Override
    public int compareTo(TargetCondition param1) {
        int v2 = super.compareTo(param1);
        if (v2 == 0) {
            LibraryRule v3 = (LibraryRule)param1;
            v2 = this.getVisibilityRank() - v3.getVisibilityRank();
            if (v2 == 0 && (v2 = LibraryRule.booleanValue((boolean)this.classRenameable) - LibraryRule.booleanValue((boolean)v3.classRenameable)) == 0) {
                v2 = LibraryRule.booleanValue((boolean)this.membersRenameable) - LibraryRule.booleanValue((boolean)v3.membersRenameable);
            }
        }
        return v2;
    }

    private final int getVisibilityRank() {
        if (this.visibilityRank != 1) return 0;
        return 1;
    }
}


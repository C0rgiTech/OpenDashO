package com.preemptive.dasho;

import com.preemptive.dasho.MemberDescriptor;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.RuleKind;

public class FieldReferenceItem
extends MemberDescriptor {
    public final String owner;
    public final String memberName;
    public final String description;
    public final boolean isIncluded;

    public FieldReferenceItem(String param1, String param2, String param3, boolean param4, boolean param5, RuleKind param6, String param7, String param8, boolean param9) {
        super(param1, param7, "", param9, param4, param6);
        this.owner = param2;
        this.memberName = param3;
        this.isIncluded = param5;
        this.description = param8;
    }

    public int compareTo(@NonNull Object param1) {
        int v2 = -1;
        if (param1 instanceof FieldReferenceItem) {
            FieldReferenceItem v3 = (FieldReferenceItem)param1;
            v2 = this.compareToClassName(v3);
            if (v2 == 0 && (v2 = this.owner == null ? (v3.owner == null ? 0 : -1) : (v3.owner == null ? 1 : this.owner.compareTo(v3.owner))) == 0) {
                v2 = MemberDescriptor.compareNames(this.memberName, v3.memberName);
            }
        } else if (param1 instanceof MemberDescriptor) {
            v2 = this.compareToDetail((MemberDescriptor)param1);
        }
        return v2;
    }

    @Override
    public String toString() {
        return this.className + " " + (this.owner == null ? "" : this.owner + " ") + this.memberName;
    }

    @Override
    public boolean isDirectory() {
        return true;
    }

    @Override
    public final int getKind() {
        return 3;
    }

    public String getDescription() {
        return this.description;
    }
}


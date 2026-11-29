package com.preemptive.dasho.bytecode.model;

import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.app.OptionToggle;
import com.preemptive.dasho.project.rules.RuleKind;
import javax.annotation.Nullable;

public abstract class MemberDescriptor
implements Comparable,
OptionToggle {
    public final String className;
    public final String memberName;
    public final String descriptor;
    private boolean required;
    private boolean staticMember;
    private boolean excluded;
    private boolean included;
    private final RuleKind typeKind;

    public MemberDescriptor(String param1, @NonNull String param2, String param3, boolean param4, boolean param5, RuleKind param6) {
        this.className = param1;
        this.memberName = param2;
        this.descriptor = param3;
        this.required = param4;
        this.staticMember = param5;
        this.typeKind = param6;
        this.included = true;
    }

    public String getClassName() {
        return this.className;
    }

    public boolean isStatic() {
        return this.staticMember;
    }

    public void setStatic(boolean param1) {
        this.staticMember = param1;
    }

    public String toString() {
        return this.className;
    }

    @Override
    public void setXIncludeAware(boolean param1) {
        this.excluded = param1;
    }

    @Override
    public boolean isExpandEntityReferences() {
        return this.excluded;
    }

    public void setIncluded(boolean param1) {
        this.included = param1;
    }

    @Override
    public boolean isIgnoringComments() {
        return this.included;
    }

    public String getMemberName() {
        return this.memberName;
    }

    public String getDescriptor() {
        return this.descriptor;
    }

    public final int hashCode() {
        return this.className.hashCode();
    }

    public final boolean equals(Object param1) {
        return this == param1 || this.compareTo(param1) == 0;
    }

    public RuleKind getTypeKind() {
        return this.typeKind;
    }

    public int compareToDetail(MemberDescriptor param1) {
        int v2 = this.compareToClassName(param1);
        if (v2 == 0) {
            v2 = MemberDescriptor.compareNames(this.memberName, param1.memberName);
        }
        if (v2 == 0) {
            v2 = this.getKind() - param1.getKind();
        }
        return v2;
    }

    public int compareToClassName(MemberDescriptor param1) {
        return MemberDescriptor.compareNames(this.className, param1.className);
    }

    public static int compareNames(String param0, String param1) {
        int v2;
        if (param0 == null) {
            v2 = param1 == null ? 0 : 1;
        } else if (param1 == null) {
            v2 = -1;
        } else if (!MemberDescriptor.hasWildcard(param0) && !MemberDescriptor.hasWildcard(param1)) {
            v2 = param0.compareTo(param1);
        } else {
            String v3 = param0.replace('*', '\uffff').replace('?', '\uffff');
            String v4 = param1.replace('*', '\uffff').replace('?', '\uffff');
            v2 = v3.compareTo(v4);
        }
        return v2;
    }

    public static boolean hasWildcard(String param0) {
        return param0.indexOf(42) >= 0 || param0.indexOf(63) >= 0;
    }

    public abstract int getKind();

    @Override
    @Nullable
    public String getMessage() {
        return null;
    }

    public boolean isRequired() {
        return this.required;
    }
}

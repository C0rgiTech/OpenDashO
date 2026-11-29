package com.preemptive.dasho;

import com.preemptive.dasho.ClassName;
import com.preemptive.dasho.MemberSignature;

public class ClassAccessRecord {
    private ClassName accessingClassName;
    private MemberSignature userAction;

    public ClassAccessRecord(ClassName param1, MemberSignature param2) {
        if (param1 == null) {
            throw new NullPointerException("accessingClassName cannot be null");
        }
        if (param2 == null) {
            throw new NullPointerException("userAction cannot be null");
        }
        this.accessingClassName = param1;
        this.userAction = param2;
    }

    public ClassName getAccessingClassName() {
        return this.accessingClassName;
    }

    public ClassName getAccessedClassName() {
        return new ClassName(this.userAction.getReturnType().getClassName());
    }

    public MemberSignature getUserAction() {
        return this.userAction;
    }

    public boolean equals(Object param1) {
        if (this == param1) {
            return true;
        }
        if (param1 == null || this.getClass() != param1.getClass()) {
            return false;
        }
        ClassAccessRecord v2 = (ClassAccessRecord)param1;
        if (!this.accessingClassName.equals(v2.accessingClassName)) {
            return false;
        }
        return this.userAction.equals(v2.userAction);
    }

    public int hashCode() {
        int v1 = this.accessingClassName.hashCode();
        v1 = 31 * v1 + this.userAction.hashCode();
        return v1;
    }
}


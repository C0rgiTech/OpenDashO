package com.preemptive.dasho.bytecode.model;

import com.preemptive.dasho.engine.rename.RenameRule;

public abstract class MemberReference
extends RenameRule {
    public final String signature;

    public MemberReference(String param1, String param2, String param3) {
        super(param1, param3);
        if (param2 == null || param2.length() == 0) {
            throw new IllegalArgumentException("signature cannot be null/blank");
        }
        this.signature = param2;
    }
}

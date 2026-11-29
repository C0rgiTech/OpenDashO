package com.preemptive.dasho;

import com.preemptive.dasho.AccessFlags;

public abstract class MemberDeclaration2
extends AccessFlags {
    public String name;

    public MemberDeclaration2(String param1, int param2) {
        super(param2);
        this.name = param1;
    }

    public String getName() {
        return this.name;
    }
}


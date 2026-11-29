package com.preemptive.dasho;

import com.preemptive.dasho.MemberReference;
import com.preemptive.dasho.TypeSignatureFormatter;

public final class FieldReference
extends MemberReference
implements Comparable<FieldReference> {
    public FieldReference(String param1, String param2, String param3) {
        super(param1, param2, param3);
    }

    public String toString() {
        return this.name + "(" + TypeSignatureFormatter.getParameterTypes(this.signature) + ")";
    }

    @Override
    public int compareTo(FieldReference param1) {
        return this.toString().compareTo(param1.toString());
    }
}


package com.preemptive.dasho.bytecode.model;


public final class MethodReference
extends MemberReference
implements Comparable<MethodReference> {
    public MethodReference(String param1, String param2, String param3) {
        super(param1, param2, param3);
    }

    public String toString() {
        return this.name;
    }

    @Override
    public int compareTo(MethodReference param1) {
        return this.getName().compareTo(param1.getName());
    }
}

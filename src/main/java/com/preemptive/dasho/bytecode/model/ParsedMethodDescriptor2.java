package com.preemptive.dasho.bytecode.model;

import com.preemptive.dasho.bytecode.attributes.MethodParameters;
import com.preemptive.dasho.project.rules.RuleKind;

public final class ParsedMethodDescriptor2
extends MemberDescriptor {
    public final String owner;
    public final String name;
    public final String displayName;
    public final MethodParameters descriptor;
    public final boolean isStatic;
    public final boolean isAbstract;

    public ParsedMethodDescriptor2(String param1, String param2, String param3, MethodParameters param4, boolean param5, boolean param6, boolean param7, RuleKind param8, String param9, String param10, boolean param11) {
        super(param1, param9, "", param11, param5, param8);
        this.owner = param2;
        this.name = param3;
        this.isStatic = param6;
        this.descriptor = param4;
        this.displayName = param10;
        this.isAbstract = param7;
    }

    public int compareTo(Object param1) {
        int v2 = -1;
        if (param1 instanceof ParsedMethodDescriptor2) {
            ParsedMethodDescriptor2 v3 = (ParsedMethodDescriptor2)param1;
            v2 = this.owner == null ? (v3.owner == null ? 0 : -1) : (v3.owner == null ? 1 : this.owner.compareTo(v3.owner));
            if (v2 == 0 && (v2 = this.compareToClassName(v3)) == 0 && (v2 = this.name == null ? (v3.name == null ? 0 : -1) : ParsedMethodDescriptor2.compareNames((String)this.name, (String)v3.name)) == 0) {
                v2 = this.descriptor == null ? (v3.descriptor == null ? 0 : -1) : this.descriptor.compareTo(v3.descriptor);
            }
        } else if (param1 instanceof MemberDescriptor) {
            v2 = this.compareToDetail((MemberDescriptor)param1);
        }
        return v2;
    }

    @Override
    public String toString() {
        return this.name == null ? this.className : this.className + " " + (this.owner == null ? "" : this.owner + " ") + this.name + "(" + this.descriptor + ")";
    }

    @Override
    public boolean isDirectory() {
        return true;
    }

    @Override
    public int getKind() {
        return 2;
    }

    public String getDisplayName() {
        return this.displayName;
    }
}

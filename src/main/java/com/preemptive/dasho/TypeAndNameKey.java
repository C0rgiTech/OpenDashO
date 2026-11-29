package com.preemptive.dasho;

import com.preemptive.dasho.BytecodeMethodModel;

public final class TypeAndNameKey
implements Comparable<TypeAndNameKey> {
    private final BytecodeMethodModel type;
    private final String name;

    public TypeAndNameKey(BytecodeMethodModel param1, String param2) {
        this.type = param1;
        this.name = param2;
    }

    public boolean equals(Object param1) {
        if (!(param1 instanceof TypeAndNameKey)) return false;
        if (this.compareTo((TypeAndNameKey)param1) != 0) return false;
        return true;
    }

    public int hashCode() {
        return this.type.hashCode();
    }

    public String toString() {
        return "Reflection use " + this.type.getName() + " - " + this.name;
    }

    @Override
    public int compareTo(TypeAndNameKey param1) {
        int v2 = this.type.ownerClass.compareTo(param1.type.ownerClass);
        if (v2 == 0 && (v2 = this.type.compareTo(param1.type)) == 0) {
            v2 = this.name.compareTo(param1.name);
        }
        return v2;
    }
}


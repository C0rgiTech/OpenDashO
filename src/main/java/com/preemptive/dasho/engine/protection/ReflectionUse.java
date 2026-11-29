package com.preemptive.dasho.engine.protection;

import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;
import com.preemptive.dasho.bytecode.model.ClassName;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

public final class ReflectionUse
implements Comparable<ReflectionUse> {
    private final BytecodeMethodModel member;
    private final String description;
    private ClassName resolvedRule;
    private Set<ClassName> possibleRules = new HashSet<ClassName>();

    public ReflectionUse(BytecodeMethodModel param1, String param2) {
        this.member = param1;
        this.description = param2;
    }

    public boolean equals(Object param1) {
        if (!(param1 instanceof ReflectionUse)) return false;
        if (this.compareTo((ReflectionUse)param1) != 0) return false;
        return true;
    }

    public int hashCode() {
        return this.member.hashCode();
    }

    public String toString() {
        StringBuilder v1 = new StringBuilder("Reflection use ").append(this.member.getName()).append(" - ").append(this.description);
        if (this.resolvedRule == null) return v1.toString();
        v1.append(" [").append(this.resolvedRule);
        if (!this.possibleRules.isEmpty()) {
            v1.append(" Possible: ");
            boolean v2 = true;
            Iterator<ClassName> v3 = this.possibleRules.iterator();
            boolean bl = true;
            while (true) {
                ClassName v4 = null;
                if (!bl || (bl = false) || !true) {
                    v1.append(v4);
                    v2 = false;
                }
                if (!v3.hasNext()) break;
                v4 = v3.next();
                if (v2) continue;
                v1.append("; ");
            }
        }
        v1.append("]");
        return v1.toString();
    }

    @Override
    public int compareTo(ReflectionUse param1) {
        int v2 = this.member.ownerClass.compareTo(param1.member.ownerClass);
        if (v2 == 0 && (v2 = this.member.compareTo(param1.member)) == 0 && (v2 = this.description.compareTo(param1.description)) == 0 && this.resolvedRule != null && param1.resolvedRule != null) {
            v2 = this.resolvedRule.compareTo(param1.resolvedRule);
        }
        return v2;
    }

    public final void setResolvedRule(ClassName param1) {
        this.resolvedRule = param1;
    }

    public final void addPossibleRule(ClassName param1) {
        this.possibleRules.add(param1);
    }
}

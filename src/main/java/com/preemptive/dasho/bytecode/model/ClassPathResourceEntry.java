package com.preemptive.dasho.bytecode.model;

import com.preemptive.dasho.project.rules.EntryPointType;
import com.preemptive.dasho.project.model.ObfuscationEntry;
import com.preemptive.dasho.project.rules.RuleKind;

public class ClassPathResourceEntry
extends MemberDescriptor {
    public final EntryPointType modifiers;
    private ObfuscationEntry classFileEntry;
    public final boolean directory;

    public ClassPathResourceEntry(ObfuscationEntry param1, RuleKind param2) {
        this(param1.getName(), param1.getType(), param1.getAnnotations(), param1.getSupertype(), param1.isDefaultPackage(), param1.isRenamePackage(), param2);
        this.classFileEntry = param1;
    }

    public ClassPathResourceEntry(String param1, EntryPointType param2, String param3, String param4, boolean param5, boolean param6, RuleKind param7) {
        super(param1, param3, param4, true, param5, param7);
        this.modifiers = param2;
        this.directory = param6;
    }

    public int compareTo(Object param1) {
        int v2 = -1;
        if (param1 instanceof ClassPathResourceEntry) {
            ClassPathResourceEntry v3 = (ClassPathResourceEntry)param1;
            v2 = this.compareToClassName(v3);
            if (v2 == 0 && (v2 = this.modifiers.getTypeId() - v3.modifiers.getTypeId()) == 0 && this.classFileEntry != null && v3.classFileEntry != null) {
                v2 = this.classFileEntry.compareTo(v3.classFileEntry);
            }
        } else if (param1 instanceof MemberDescriptor) {
            v2 = this.compareToDetail((MemberDescriptor)param1);
        }
        return v2;
    }

    @Override
    public String toString() {
        return this.className + " - " + this.modifiers;
    }

    @Override
    public boolean isDirectory() {
        return true;
    }

    @Override
    public final int getKind() {
        return this.modifiers.getTypeId();
    }

    public ObfuscationEntry getClassFileEntry() {
        return this.classFileEntry;
    }
}

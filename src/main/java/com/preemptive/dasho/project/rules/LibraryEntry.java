package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.bytecode.model.MemberDescriptor;

public class LibraryEntry
extends MemberDescriptor {
    private final String libraryName;
    private final boolean userEntry;
    private final boolean optionalEntry;

    public LibraryEntry(String param1, String param2, String param3, boolean param4, boolean param5) {
        super(param1, param2, param3, param4, param5, (RuleKind)null);
        this.libraryName = param1;
        this.userEntry = param4;
        this.optionalEntry = param5;
    }

    public String getLibraryName() {
        return this.libraryName;
    }

    public int compareTo(Object param1) {
        int v2 = -1;
        if (param1 instanceof LibraryEntry) {
            LibraryEntry v3 = (LibraryEntry)param1;
            v2 = this.libraryName.compareTo(v3.libraryName);
        } else if (param1 instanceof MemberDescriptor) {
            v2 = this.compareToDetail((MemberDescriptor)param1);
        }
        return v2;
    }

    @Override
    public String toString() {
        return this.libraryName + " - Library";
    }

    @Override
    public boolean isDirectory() {
        return false;
    }

    public boolean isRequiredLibrary() {
        return this.userEntry;
    }

    public boolean isOptionalLibrary() {
        return this.optionalEntry;
    }

    @Override
    public boolean isExpandEntityReferences() {
        return true;
    }

    @Override
    public final int getKind() {
        return 0;
    }
}

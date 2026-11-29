package com.preemptive.dasho.bytecode.model;

import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class ClassPathEntry {
    private final String path;
    private final EntryKind kind;
    private final String packageName;
    private final Set<String> excludedNames;

    public ClassPathEntry(String param1, EntryKind param2) {
        this(param1, param2, null, null);
    }

    public ClassPathEntry(String param1, EntryKind param2, String param3, Set<String> param4) {
        this.path = param1;
        this.kind = param2;
        this.packageName = param3;
        if (param4 == null) {
            this.excludedNames = null;
            return;
        }
        this.excludedNames = Collections.unmodifiableSet(new HashSet<String>(param4));
    }

    public boolean equals(Object param1) {
        if (this == param1) {
            return true;
        }
        if (param1 == null) return false;
        if (this.getClass() != param1.getClass()) {
            return false;
        }
        ClassPathEntry v2 = (ClassPathEntry)param1;
        if (!Objects.equals(this.path, v2.path)) return false;
        if (this.kind != v2.kind) return false;
        if (!Objects.equals(this.packageName, v2.packageName)) return false;
        return true;
    }

    public int hashCode() {
        return Objects.hash(new Object[]{this.path, this.kind, this.packageName});
    }

    public String getPath() {
        return this.path;
    }

    public EntryKind getKind() {
        return this.kind;
    }

    public String getPackageName() {
        return this.packageName;
    }

    public Set<String> getExcludedNames() {
        return this.excludedNames;
    }

    public static enum EntryKind {
        INPUT_PATH,
        LIBRARY,
        PATH_MAP;

    }
}

package com.preemptive.dasho;

import com.preemptive.dasho.ClassInfo;

public interface ClassNameMapper {
    public String escapeIdentifier(ClassInfo var1, String var2);

    public String escapeQualifiedName(ClassInfo var1, String var2, String var3);

    public boolean isIdentity();
}


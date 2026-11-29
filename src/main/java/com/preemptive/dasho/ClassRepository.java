package com.preemptive.dasho;

import com.preemptive.dasho.ClassInfo;
import com.preemptive.dasho.ClassName;
import com.preemptive.dasho.ClassReferenceImpl;
import com.preemptive.dasho.ModuleInfoScanner;
import com.preemptive.exception.DashOException;
import javax.annotation.Nullable;

public interface ClassRepository {
    @Nullable
    public ClassInfo getClassByName(String var1);

    @Nullable
    public ClassInfo findClassByType(ClassName var1);

    public ClassInfo findClass(String var1) throws DashOException;

    public ClassInfo parseRuleName(String var1) throws DashOException;

    public ClassInfo loadClassByType(ClassName var1) throws DashOException;

    public ClassInfo createRuleFromModel(ClassName var1) throws DashOException;

    public ClassInfo resolveClass(String var1) throws DashOException;

    public ModuleInfoScanner getConstantPoolClass(ClassReferenceImpl var1) throws DashOException;

    public boolean hasClass(String var1);

    public boolean containsClassForType(ClassName var1);
}


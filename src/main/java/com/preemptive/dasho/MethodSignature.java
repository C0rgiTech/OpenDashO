package com.preemptive.dasho;

import com.preemptive.dasho.DebugItem2;
import com.preemptive.dasho.PackageName;
import com.preemptive.dasho.TypeName;
import com.preemptive.dasho.VariableNameInfo;
import javax.annotation.Nullable;

public interface MethodSignature
extends DebugItem2,
VariableNameInfo {
    public int getAccessFlags();

    @Nullable
    public TypeName getDeclaringType();

    @Nullable
    public PackageName getDeclaringTypeRef();

    @Nullable
    public TypeName getDescriptorReference();
}


package com.preemptive.dasho.android.dex;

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

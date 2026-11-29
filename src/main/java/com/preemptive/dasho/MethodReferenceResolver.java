package com.preemptive.dasho;

import com.preemptive.dasho.DiagnosticMessage2;
import com.preemptive.dasho.IndexSection;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.QualifiedName;

public interface MethodReferenceResolver<StringKey, TypeKey, ProtoRefKey extends QualifiedName, MethodRefKey extends DiagnosticMessage2, MethodKey>
extends IndexSection<MethodRefKey> {
    @NonNull
    public MethodRefKey resolveMethodReference(@NonNull MethodKey var1);

    @NonNull
    public TypeKey getDefiningType(@NonNull MethodRefKey var1);

    @NonNull
    public ProtoRefKey getPrototype(@NonNull MethodRefKey var1);

    @NonNull
    public ProtoRefKey toPrototypeFromReference(@NonNull MethodKey var1);

    @NonNull
    public StringKey getDescriptor(@NonNull MethodRefKey var1);

    public int getMethodIndex(@NonNull MethodKey var1);
}


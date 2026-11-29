package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.annotations.NonNull;

public interface FieldReferenceIndex<StringKey, TypeKey, FieldRefKey extends FieldReference2, FieldKey>
extends IndexSection<FieldRefKey> {
    @NonNull
    public TypeKey getDeclaringType(@NonNull FieldRefKey var1);

    @NonNull
    public TypeKey getMemberName(@NonNull FieldRefKey var1);

    @NonNull
    public StringKey getDescriptor(@NonNull FieldRefKey var1);

    public int visitInstruction(@NonNull FieldKey var1);
}

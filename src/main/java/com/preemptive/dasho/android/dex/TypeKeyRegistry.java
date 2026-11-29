package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.annotations.NonNull;

public interface TypeKeyRegistry<StringKey, TypeKey, TypeRef extends PackageName>
extends KeyOffsetLookup<TypeKey> {
    @NonNull
    public StringKey getNameKey(@NonNull TypeKey var1);

    public int getTypeId(@NonNull TypeRef var1);
}

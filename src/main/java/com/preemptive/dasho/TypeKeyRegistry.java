package com.preemptive.dasho;

import com.preemptive.dasho.KeyOffsetLookup;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PackageName;

public interface TypeKeyRegistry<StringKey, TypeKey, TypeRef extends PackageName>
extends KeyOffsetLookup<TypeKey> {
    @NonNull
    public StringKey getNameKey(@NonNull TypeKey var1);

    public int getTypeId(@NonNull TypeRef var1);
}


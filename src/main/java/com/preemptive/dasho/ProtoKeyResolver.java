package com.preemptive.dasho;

import com.preemptive.dasho.IndexSection;
import com.preemptive.dasho.NonNull;
import javax.annotation.Nullable;

public interface ProtoKeyResolver<StringKey, TypeKey, ProtoKey, TypeListKey>
extends IndexSection<ProtoKey> {
    @NonNull
    public StringKey createValueList(@NonNull ProtoKey var1);

    @NonNull
    public TypeKey getDisplayName(@NonNull ProtoKey var1);

    @Nullable
    public TypeListKey getTypeListKey(@NonNull ProtoKey var1);
}


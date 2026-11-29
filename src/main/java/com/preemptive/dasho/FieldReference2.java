package com.preemptive.dasho;

import com.preemptive.dasho.DexReference;
import com.preemptive.dasho.NonNull;
import javax.annotation.Nullable;

public interface FieldReference2
extends DexReference,
Comparable<FieldReference2> {
    @NonNull
    public String getDefiningClass();

    @NonNull
    public String getName();

    @NonNull
    public String getType();

    public int hashCode();

    public boolean equals(@Nullable Object var1);

    @Override
    public int compareTo(@NonNull FieldReference2 var1);
}


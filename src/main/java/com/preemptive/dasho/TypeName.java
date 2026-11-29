package com.preemptive.dasho;

import com.preemptive.dasho.DexReference;
import com.preemptive.dasho.NonNull;
import javax.annotation.Nullable;

public interface TypeName
extends DexReference,
CharSequence,
Comparable<CharSequence> {
    @NonNull
    public String getClassName();

    public int hashCode();

    public boolean equals(@Nullable Object var1);

    @Override
    public int compareTo(@NonNull CharSequence var1);
}


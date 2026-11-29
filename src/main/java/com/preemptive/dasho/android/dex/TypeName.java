package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.annotations.NonNull;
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

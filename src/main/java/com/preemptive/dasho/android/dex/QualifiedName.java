package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.annotations.NonNull;
import java.util.List;
import javax.annotation.Nullable;

public interface QualifiedName
extends DexReference,
Comparable<QualifiedName> {
    @NonNull
    public List<? extends CharSequence> getQualifiers();

    @NonNull
    public String getName();

    public int hashCode();

    public boolean equals(@Nullable Object var1);

    @Override
    public int compareTo(@NonNull QualifiedName var1);
}

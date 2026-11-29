package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.annotations.NonNull;
import javax.annotation.Nullable;

public interface MemberReferenceEntry
extends Comparable<MemberReferenceEntry> {
    @Nullable
    public String getName();

    @Nullable
    public PackageName getNameProvider();

    public int getPosition();

    public int hashCode();

    public boolean equals(@Nullable Object var1);

    @Override
    public int compareTo(@NonNull MemberReferenceEntry var1);
}

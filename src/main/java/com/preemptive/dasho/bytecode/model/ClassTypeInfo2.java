package com.preemptive.dasho.bytecode.model;

import com.preemptive.dasho.android.dex.DexItemRef;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.collections.PriorityValue;
import java.util.Set;
import javax.annotation.Nullable;

public interface ClassTypeInfo2
extends PriorityValue,
DexItemRef {
    @NonNull
    public String getName();

    @NonNull
    public Set<? extends NamedTypedItem> getMemberSet();

    public int hashCode();

    public boolean equals(@Nullable Object var1);

    @Override
    public int compareTo(@NonNull PriorityValue var1);
}

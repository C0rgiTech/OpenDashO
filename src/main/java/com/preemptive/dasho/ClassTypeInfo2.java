package com.preemptive.dasho;

import com.preemptive.dasho.DexItemRef;
import com.preemptive.dasho.NamedTypedItem;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PriorityValue;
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


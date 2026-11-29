package com.preemptive.dasho.bytecode.model;

import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.collections.PriorityValue;
import javax.annotation.Nullable;

public interface NamedTypedItem
extends Comparable<NamedTypedItem> {
    @NonNull
    public String getName();

    @NonNull
    public PriorityValue getType();

    public int hashCode();

    public boolean equals(@Nullable Object var1);

    @Override
    public int compareTo(NamedTypedItem var1);
}

package com.preemptive.dasho;

import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PriorityValue;
import com.preemptive.dasho.QualifiedName;
import javax.annotation.Nullable;

public interface PrototypeValue
extends PriorityValue {
    @NonNull
    public QualifiedName getPrototype();

    public int hashCode();

    public boolean equals(@Nullable Object var1);

    @Override
    public int compareTo(@NonNull PriorityValue var1);
}


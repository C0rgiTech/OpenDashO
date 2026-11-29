package com.preemptive.dasho;

import com.preemptive.dasho.DexItemRef;
import com.preemptive.dasho.NamedTypedItem;
import com.preemptive.dasho.NonNull;
import java.util.Set;
import javax.annotation.Nullable;

public interface AnnotatedMember
extends DexItemRef,
Comparable<AnnotatedMember> {
    public int getAnnotationIndex();

    @NonNull
    public String getTypeDescriptor();

    @NonNull
    public Set<? extends NamedTypedItem> getElementValues();

    public int hashCode();

    public boolean equals(@Nullable Object var1);

    @Override
    public int compareTo(AnnotatedMember var1);
}


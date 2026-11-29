package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.annotations.NonNull;
import java.util.Collection;

public interface AnnotationSetProvider<AnnotationKey extends AnnotatedMember, AnnotationSetKey>
extends KeyIndexLookup<AnnotationSetKey> {
    @NonNull
    public Collection<? extends AnnotationKey> collectTypesFor(@NonNull AnnotationSetKey var1);
}

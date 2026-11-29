package com.preemptive.dasho;

import com.preemptive.dasho.AnnotatedMember;
import com.preemptive.dasho.KeyIndexLookup;
import com.preemptive.dasho.NonNull;
import java.util.Collection;

public interface AnnotationSetProvider<AnnotationKey extends AnnotatedMember, AnnotationSetKey>
extends KeyIndexLookup<AnnotationSetKey> {
    @NonNull
    public Collection<? extends AnnotationKey> collectTypesFor(@NonNull AnnotationSetKey var1);
}


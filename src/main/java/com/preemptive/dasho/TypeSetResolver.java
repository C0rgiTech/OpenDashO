package com.preemptive.dasho;

import com.preemptive.dasho.AnnotatedMember;
import com.preemptive.dasho.AnnotationIndexer;
import com.preemptive.dasho.AnnotationSetProvider;
import com.preemptive.dasho.KeyIndexConverter;
import com.preemptive.dasho.MutableDexPool;
import com.preemptive.dasho.NonNull;
import java.util.Collection;
import java.util.Set;

public class TypeSetResolver
extends KeyIndexConverter<Set<? extends AnnotatedMember>>
implements AnnotationSetProvider<AnnotatedMember, Set<? extends AnnotatedMember>> {
    public TypeSetResolver(@NonNull MutableDexPool param1) {
        super(param1);
    }

    public void setTypes(@NonNull Set<? extends AnnotatedMember> param1) {
        Integer v2;
        if (param1.size() > 0 && (v2 = this.values.put(param1, 0)) == null) {
            for (AnnotatedMember annotatedMember : param1) {
                ((AnnotationIndexer)this.owner.classDataPool).addAnnotation(annotatedMember);
            }
        }
    }

    @NonNull
    public Collection<? extends AnnotatedMember> collectTypesFor(@NonNull Set<? extends AnnotatedMember> param1) {
        return param1;
    }
}


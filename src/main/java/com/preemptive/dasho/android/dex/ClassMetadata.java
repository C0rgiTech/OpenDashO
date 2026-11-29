package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.bytecode.model.AnnotationNode;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.collections.PriorityValue;
import java.util.Set;
import javax.annotation.Nullable;

public interface ClassMetadata
extends FieldReference2,
AnnotationNode {
    @Override
    @NonNull
    public String getDefiningClass();

    @Override
    @NonNull
    public String getName();

    @Override
    @NonNull
    public String getType();

    public int getAccessFlags();

    @Nullable
    public PriorityValue getDeclaringClass();

    @NonNull
    public Set<? extends AnnotatedMember> getAnnotations();

    @NonNull
    public Set<HiddenApiRestriction> getDeclaredMembers();
}

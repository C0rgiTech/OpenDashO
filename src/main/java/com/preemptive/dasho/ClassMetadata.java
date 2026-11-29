package com.preemptive.dasho;

import com.preemptive.dasho.AnnotatedMember;
import com.preemptive.dasho.AnnotationNode;
import com.preemptive.dasho.FieldReference2;
import com.preemptive.dasho.HiddenApiRestriction;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PriorityValue;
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


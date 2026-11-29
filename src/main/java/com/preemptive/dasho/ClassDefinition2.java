package com.preemptive.dasho;

import com.preemptive.dasho.AnnotatedMember;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PackageName;
import com.preemptive.dasho.VariableNameInfo;
import java.util.Set;
import javax.annotation.Nullable;

public interface ClassDefinition2
extends PackageName,
VariableNameInfo {
    @Override
    @NonNull
    public String getName();

    @NonNull
    public Set<? extends AnnotatedMember> getMembers();

    @Override
    @Nullable
    public String getOwner();

    @Override
    @Nullable
    public String getDescriptor();
}


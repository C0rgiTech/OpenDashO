package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.annotations.NonNull;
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

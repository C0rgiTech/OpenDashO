package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.bytecode.model.AnnotationNode;
import com.preemptive.dasho.annotations.NonNull;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;

public interface ArtifactDescriptor
extends DiagnosticMessage2,
AnnotationNode {
    @Override
    @NonNull
    public String getDeclaringClass();

    @Override
    @NonNull
    public String getArtifactId();

    @NonNull
    public List<? extends ClassDefinition2> getDependencies();

    @Override
    @NonNull
    public String getSeverityName();

    public int getAccessFlags();

    @NonNull
    public Set<? extends AnnotatedMember> getAnnotationTypes();

    @NonNull
    public Set<HiddenApiRestriction> getHiddenApiRestrictions();

    @Nullable
    public ItemCollection getClassData();
}

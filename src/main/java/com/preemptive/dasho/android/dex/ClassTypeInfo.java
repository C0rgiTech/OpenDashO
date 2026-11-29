package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.annotations.NonNull;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;

public interface ClassTypeInfo
extends PackageName,
AnnotatedItem {
    @Override
    @NonNull
    public String getName();

    public int getAccessFlags();

    @Nullable
    public String getDescriptor();

    @NonNull
    public List<String> getAttributeNames();

    @Nullable
    public String getInternalName();

    @NonNull
    public Set<? extends AnnotatedMember> getReferencedTypes();

    @NonNull
    public Iterable<? extends ClassMetadata> getMacroIterable();

    @NonNull
    public Iterable<? extends ClassMetadata> getAutoImportIterable();

    @NonNull
    public Iterable<? extends ArtifactDescriptor> getAutoIncludeIterable();

    @NonNull
    public Iterable<? extends ArtifactDescriptor> getIncludeIterable();
}

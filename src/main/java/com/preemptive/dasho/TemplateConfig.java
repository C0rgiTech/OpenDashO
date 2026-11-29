package com.preemptive.dasho;

import com.preemptive.dasho.AnnotatedMember;
import com.preemptive.dasho.BaseStringReference;
import com.preemptive.dasho.ClassMetadata;
import com.preemptive.dasho.ClassTypeInfo;
import com.preemptive.dasho.ContiguousSet;
import com.preemptive.dasho.ImmutableList;
import com.preemptive.dasho.Iterables;
import com.preemptive.dasho.Iterators;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Ordering;
import com.preemptive.dasho.RenamingWrapper;
import com.preemptive.dasho.TypeCollectionSet;
import java.util.AbstractCollection;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.SortedSet;
import javax.annotation.Nullable;

public class TemplateConfig
extends BaseStringReference
implements ClassTypeInfo {
    @NonNull
    public final ClassTypeInfo templateName;
    @NonNull
    public final TypeCollectionSet.TypeCollectionKey<List<String>> templateEncoding;
    @NonNull
    public final ContiguousSet<ClassMetadata> templateNamespace;
    @NonNull
    public final ContiguousSet<ClassMetadata> templateImports;
    @NonNull
    public final ContiguousSet<RenamingWrapper> templateMacros;
    @NonNull
    public final ContiguousSet<RenamingWrapper> templateAutoImports;
    public int templateIncludes = -1;
    public int templateGlobals = 0;

    public TemplateConfig(@NonNull ClassTypeInfo param1) {
        this.templateName = param1;
        this.templateEncoding = (TypeCollectionSet.TypeCollectionKey<List<String>>)(TypeCollectionSet.TypeCollectionKey<?>)new TypeCollectionSet.TypeCollectionKey<ImmutableList<String>>(ImmutableList.copyOfCollection(param1.getAttributeNames()));
        this.templateNamespace = ContiguousSet.copyOfSorted(param1.getMacroIterable());
        this.templateImports = ContiguousSet.copyOfSorted(param1.getAutoImportIterable());
        this.templateMacros = ContiguousSet.copyOfSorted(Iterables.transform(param1.getAutoIncludeIterable(), RenamingWrapper.PAIR_MAP));
        this.templateAutoImports = ContiguousSet.copyOfSorted(Iterables.transform(param1.getIncludeIterable(), RenamingWrapper.PAIR_MAP));
    }

    @Override
    @NonNull
    public String getName() {
        return this.templateName.getName();
    }

    @Override
    public int getAccessFlags() {
        return this.templateName.getAccessFlags();
    }

    @Override
    @Nullable
    public String getDescriptor() {
        return this.templateName.getDescriptor();
    }

    @Override
    @NonNull
    public List<String> getAttributeNames() {
        return (List)this.templateEncoding.types;
    }

    @Override
    @NonNull
    public Iterable<? extends ClassMetadata> getMacroIterable() {
        return this.templateNamespace;
    }

    @Override
    @NonNull
    public Iterable<? extends ClassMetadata> getAutoImportIterable() {
        return this.templateImports;
    }

    @Override
    @NonNull
    public Iterable<? extends ArtifactDescriptor> getIncludeIterable() {
        return java.util.Collections.emptyList();
    }

    @Override
    @NonNull
    public Iterable<? extends ArtifactDescriptor> getAutoIncludeIterable() {
        return java.util.Collections.emptyList();
    }

    @Override
    @Nullable
    public String getInternalName() {
        return this.templateName.getInternalName();
    }

    @Override
    @NonNull
    public Set<? extends AnnotatedMember> getReferencedTypes() {
        return this.templateName.getReferencedTypes();
    }

    @NonNull
    public SortedSet<ClassMetadata> getSortedMacros() {
        return this.templateNamespace;
    }

    @NonNull
    public SortedSet<ClassMetadata> getAutoImports() {
        return this.templateImports;
    }

    @NonNull
    public Collection<ClassMetadata> getAllMacros() {
        return new AbstractCollection<ClassMetadata>(){

            @Override
            @NonNull
            public Iterator<ClassMetadata> iterator() {
                return Iterators.mergeSorted(ImmutableList.ofTwo(TemplateConfig.this.templateNamespace.iterator(), TemplateConfig.this.templateImports.iterator()), Ordering.natural());
            }

            @Override
            public int size() {
                return TemplateConfig.this.templateNamespace.size() + TemplateConfig.this.templateImports.size();
            }
        };
    }

    @NonNull
    public SortedSet<RenamingWrapper> getSortedAutoIncludes() {
        return this.templateMacros;
    }

    @NonNull
    public SortedSet<RenamingWrapper> getSortedIncludes() {
        return this.templateAutoImports;
    }

    @NonNull
    public Collection<RenamingWrapper> getGlobals() {
        return new AbstractCollection<RenamingWrapper>(){

            @Override
            @NonNull
            public Iterator<RenamingWrapper> iterator() {
                return Iterators.mergeSorted(ImmutableList.ofTwo(TemplateConfig.this.templateMacros.iterator(), TemplateConfig.this.templateAutoImports.iterator()), Ordering.natural());
            }

            @Override
            public int size() {
                return TemplateConfig.this.templateMacros.size() + TemplateConfig.this.templateAutoImports.size();
            }
        };
    }
}


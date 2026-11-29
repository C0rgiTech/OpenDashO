package com.preemptive.dasho;

import com.preemptive.dasho.AnnotatedMember;
import com.preemptive.dasho.ArtifactDescriptor;
import com.preemptive.dasho.BaseMethodReference;
import com.preemptive.dasho.ClassDefinition2;
import com.preemptive.dasho.Function;
import com.preemptive.dasho.HiddenApiRestriction;
import com.preemptive.dasho.ItemCollection;
import com.preemptive.dasho.NonNull;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;

public class RenamingWrapper
extends BaseMethodReference
implements ArtifactDescriptor {
    @NonNull
    private final ArtifactDescriptor delegate;
    public int renameCount = 0;
    public int referenceCount = 0;
    public static final Function<ArtifactDescriptor, RenamingWrapper> PAIR_MAP = new Function<ArtifactDescriptor, RenamingWrapper>(){

        public RenamingWrapper apply(ArtifactDescriptor param1) {
            return new RenamingWrapper(param1);
        }
    };

    public RenamingWrapper(@NonNull ArtifactDescriptor param1) {
        this.delegate = param1;
    }

    @Override
    @NonNull
    public String getDeclaringClass() {
        return this.delegate.getDeclaringClass();
    }

    @Override
    @NonNull
    public String getArtifactId() {
        return this.delegate.getArtifactId();
    }

    @Override
    @NonNull
    public List<? extends CharSequence> getParameterTypes() {
        return this.delegate.getParameterTypes();
    }

    @Override
    @NonNull
    public List<? extends ClassDefinition2> getDependencies() {
        return this.delegate.getDependencies();
    }

    @Override
    @NonNull
    public String getSeverityName() {
        return this.delegate.getSeverityName();
    }

    @Override
    public int getAccessFlags() {
        return this.delegate.getAccessFlags();
    }

    @Override
    @NonNull
    public Set<? extends AnnotatedMember> getAnnotationTypes() {
        return this.delegate.getAnnotationTypes();
    }

    @Override
    @NonNull
    public Set<HiddenApiRestriction> getHiddenApiRestrictions() {
        return this.delegate.getHiddenApiRestrictions();
    }

    @Override
    @Nullable
    public ItemCollection getClassData() {
        return this.delegate.getClassData();
    }
}


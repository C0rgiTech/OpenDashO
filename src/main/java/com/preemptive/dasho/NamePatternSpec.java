package com.preemptive.dasho;

import com.preemptive.dasho.BaseMethodProtoReference;
import com.preemptive.dasho.ImmutableList;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.QualifiedName;
import com.preemptive.dasho.ReferenceKey;
import com.preemptive.dasho.StringFilterChain;
import java.util.List;
import javax.annotation.Nullable;

public class NamePatternSpec
extends BaseMethodProtoReference
implements ReferenceKey {
    @NonNull
    public final ImmutableList<String> names;
    @NonNull
    public final String pattern;

    public NamePatternSpec(@Nullable Iterable<? extends CharSequence> param1, @NonNull String param2) {
        this.names = StringFilterChain.filterIterable(param1);
        this.pattern = param2;
    }

    @NonNull
    public static NamePatternSpec from(@NonNull QualifiedName param0) {
        if (param0 instanceof NamePatternSpec) {
            return (NamePatternSpec)param0;
        }
        return new NamePatternSpec(param0.getQualifiers(), param0.getName());
    }

    @Override
    public List<? extends CharSequence> getQualifiers() {
        return this.names;
    }

    @Override
    public String getName() {
        return this.pattern;
    }
}


package com.preemptive.dasho;

import com.preemptive.dasho.BaseFieldReference;
import com.preemptive.dasho.FieldReference2;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.ReferenceKey;

public class ImmutableFieldReference
extends BaseFieldReference
implements ReferenceKey {
    @NonNull
    public final String definingClass;
    @NonNull
    public final String name;
    @NonNull
    public final String type;

    public ImmutableFieldReference(@NonNull String param1, @NonNull String param2, @NonNull String param3) {
        this.definingClass = param1;
        this.name = param2;
        this.type = param3;
    }

    @NonNull
    public static ImmutableFieldReference creater5(@NonNull FieldReference2 param0) {
        if (param0 instanceof ImmutableFieldReference) {
            return (ImmutableFieldReference)param0;
        }
        return new ImmutableFieldReference(param0.getDefiningClass(), param0.getName(), param0.getType());
    }

    @Override
    @NonNull
    public String getDefiningClass() {
        return this.definingClass;
    }

    @Override
    @NonNull
    public String getName() {
        return this.name;
    }

    @Override
    @NonNull
    public String getType() {
        return this.type;
    }
}


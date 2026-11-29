package com.preemptive.dasho;

import com.preemptive.dasho.AbstractCollectionElement;
import com.preemptive.dasho.EncodedValue;
import com.preemptive.dasho.FieldRefHolder;
import com.preemptive.dasho.ImmutableFieldReference;
import com.preemptive.dasho.NonNull;

public class FieldHandleValue
extends AbstractCollectionElement
implements EncodedValue {
    @NonNull
    public final ImmutableFieldReference fieldReference;

    public FieldHandleValue(@NonNull ImmutableFieldReference param1) {
        this.fieldReference = param1;
    }

    public static FieldHandleValue fromFieldHandle(FieldRefHolder param0) {
        if (param0 instanceof FieldHandleValue) {
            return (FieldHandleValue)param0;
        }
        return new FieldHandleValue(ImmutableFieldReference.creater5(param0.getFieldReference()));
    }

    @Override
    @NonNull
    public ImmutableFieldReference getFieldReference() {
        return this.fieldReference;
    }
}


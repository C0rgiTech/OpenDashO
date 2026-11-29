package com.preemptive.dasho;

import com.preemptive.dasho.AbstractRefElement;
import com.preemptive.dasho.EncodedValue;
import com.preemptive.dasho.FieldRefValue;
import com.preemptive.dasho.ImmutableFieldReference;
import com.preemptive.dasho.NonNull;

public class FieldReferenceValue
extends AbstractRefElement
implements EncodedValue {
    @NonNull
    public final ImmutableFieldReference fieldReference;

    public FieldReferenceValue(@NonNull ImmutableFieldReference param1) {
        this.fieldReference = param1;
    }

    public static FieldReferenceValue fromFieldReference(@NonNull FieldRefValue param0) {
        if (param0 instanceof FieldReferenceValue) {
            return (FieldReferenceValue)param0;
        }
        return new FieldReferenceValue(ImmutableFieldReference.creater5(param0.getFieldReference()));
    }

    @Override
    @NonNull
    public ImmutableFieldReference getFieldReference() {
        return this.fieldReference;
    }
}


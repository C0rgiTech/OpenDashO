package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.bytecode.model.FieldRefValue;
import com.preemptive.dasho.annotations.NonNull;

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

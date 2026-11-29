package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.bytecode.model.FieldRefHolder;
import com.preemptive.dasho.annotations.NonNull;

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

package com.preemptive.dasho;

import com.preemptive.dasho.AbstractNamedElement2;
import com.preemptive.dasho.ConnectionTarget;
import com.preemptive.dasho.EncodedValue;
import com.preemptive.dasho.MethodRefValue;
import com.preemptive.dasho.NonNull;

public class MethodReferenceValue
extends AbstractNamedElement2
implements EncodedValue {
    @NonNull
    public final ConnectionTarget methodReference;

    public MethodReferenceValue(@NonNull ConnectionTarget param1) {
        this.methodReference = param1;
    }

    public static MethodReferenceValue fromMethodReference(@NonNull MethodRefValue param0) {
        if (param0 instanceof MethodReferenceValue) {
            return (MethodReferenceValue)param0;
        }
        return new MethodReferenceValue(ConnectionTarget.createFrom(param0.getMethodReference()));
    }

    @Override
    @NonNull
    public ConnectionTarget getMethodReference() {
        return this.methodReference;
    }
}


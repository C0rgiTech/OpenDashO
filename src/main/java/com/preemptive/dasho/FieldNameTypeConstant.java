package com.preemptive.dasho;

import com.preemptive.dasho.AbstractComparableElement;
import com.preemptive.dasho.EncodedValue;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.StringValue;

public class FieldNameTypeConstant
extends AbstractComparableElement
implements EncodedValue {
    @NonNull
    public final String value;

    public FieldNameTypeConstant(@NonNull String param1) {
        this.value = param1;
    }

    public static FieldNameTypeConstant valueOf(@NonNull StringValue param0) {
        if (param0 instanceof FieldNameTypeConstant) {
            return (FieldNameTypeConstant)param0;
        }
        return new FieldNameTypeConstant(param0.getString());
    }

    @Override
    @NonNull
    public String getString() {
        return this.value;
    }
}


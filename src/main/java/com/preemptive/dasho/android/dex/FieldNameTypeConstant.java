package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.text.StringValue;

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

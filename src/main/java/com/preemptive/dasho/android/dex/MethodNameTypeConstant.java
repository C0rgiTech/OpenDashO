package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.support.collections.AbstractValueElement;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.text.TextValue;

public class MethodNameTypeConstant
extends AbstractValueElement
implements EncodedValue {
    @NonNull
    public final String value;

    public MethodNameTypeConstant(@NonNull String param1) {
        this.value = param1;
    }

    public static MethodNameTypeConstant valueOf(@NonNull TextValue param0) {
        if (param0 instanceof MethodNameTypeConstant) {
            return (MethodNameTypeConstant)param0;
        }
        return new MethodNameTypeConstant(param0.getString());
    }

    @Override
    @NonNull
    public String getString() {
        return this.value;
    }
}

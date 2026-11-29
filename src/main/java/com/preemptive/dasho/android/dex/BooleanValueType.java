package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.bytecode.model.AsmType;

public abstract class BooleanValueType
extends AsmType {
    @Override
    public final int getSortCode() {
        return 1;
    }
}

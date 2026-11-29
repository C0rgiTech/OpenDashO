package com.preemptive.dasho;

import com.preemptive.dasho.AsmType;

public abstract class BooleanValueType
extends AsmType {
    @Override
    public final int getSortCode() {
        return 1;
    }
}


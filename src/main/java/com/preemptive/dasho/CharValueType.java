package com.preemptive.dasho;

import com.preemptive.dasho.AsmType;

public abstract class CharValueType
extends AsmType {
    @Override
    public final int getSortCode() {
        return 2;
    }
}


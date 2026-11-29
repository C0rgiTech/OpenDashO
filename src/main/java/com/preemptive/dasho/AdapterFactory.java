package com.preemptive.dasho;

import com.preemptive.dasho.ObfuscationStep;
import com.preemptive.dasho.ValueProvider2;

public interface AdapterFactory<TAdaptee, TAdapter extends ValueProvider2<TAdaptee>> {
    public TAdapter create(TAdaptee var1, ObfuscationStep var2);
}


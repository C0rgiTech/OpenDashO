package com.preemptive.dasho.project.model;

import com.preemptive.dasho.engine.ObfuscationStep;
import com.preemptive.dasho.support.collections.ValueProvider2;

public interface AdapterFactory<TAdaptee, TAdapter extends ValueProvider2<TAdaptee>> {
    public TAdapter create(TAdaptee var1, ObfuscationStep var2);
}

package com.preemptive.dasho.support.io;

import com.preemptive.dasho.engine.rename.NameLookupResult;

public interface StringInputValidator<T> {
    public NameLookupResult validate(T var1, boolean var2);
}

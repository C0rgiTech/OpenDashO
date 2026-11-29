package com.preemptive.dasho;

import java.io.IOException;

public interface CacheValueLoader<T, C> {
    public C bridge$createConnection(T var1) throws IOException;
}


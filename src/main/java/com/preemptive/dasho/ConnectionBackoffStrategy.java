package com.preemptive.dasho;

import com.preemptive.dasho.HttpResponse;

public interface ConnectionBackoffStrategy {
    public boolean shouldBackoffOnException(Throwable var1);

    public boolean shouldBackoff(HttpResponse var1);
}


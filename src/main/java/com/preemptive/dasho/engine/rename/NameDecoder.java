package com.preemptive.dasho.engine.rename;

public interface NameDecoder {
    public void reset();

    public String nextName();
}

package com.preemptive.dasho;

import com.preemptive.dasho.Connector;
import java.io.Closeable;

public interface CloseableSession
extends Connector,
Closeable {
    @Override
    public void close();

    public boolean isAccepting();
}


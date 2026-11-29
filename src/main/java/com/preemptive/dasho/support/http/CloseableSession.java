package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.http.server.Connector;
import java.io.Closeable;

public interface CloseableSession
extends Connector,
Closeable {
    @Override
    public void close();

    public boolean isAccepting();
}

package com.preemptive.dasho.support.io;

import java.io.Closeable;
import java.io.IOException;

public interface CloseableBuffer
extends Closeable {
    @Override
    public void close() throws IOException;

    public boolean hasRemaining();

    public boolean isClosed();

    public void setReadTimeout(int var1);

    public void shutdownConnection() throws IOException;
}

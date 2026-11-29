package com.preemptive.dasho;

import com.preemptive.dasho.AsyncOperationListener;
import com.preemptive.dasho.ChunkedStream;
import java.io.Closeable;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.ReadPendingException;
import java.nio.channels.WritePendingException;

public interface NetworkConnection
extends Closeable {
    public InetSocketAddress getRemoteSocketAddress2();

    public InetSocketAddress getRemoteSocketAddress();

    public boolean isOpen();

    public void shutdownOutput2();

    public boolean isFillInterested();

    public boolean isClosed();

    @Override
    public void close();

    public int fill(ByteBuffer var1) throws IOException;

    public boolean flush(ByteBuffer ... var1) throws IOException;

    public long getCreatedTimestamp();

    public void setCreatedTime(long var1);

    public void onDataAvailable(AsyncOperationListener var1) throws ReadPendingException;

    public boolean removeConnection(AsyncOperationListener var1);

    public boolean isFillInterested2();

    public void write(AsyncOperationListener var1, ByteBuffer ... var2) throws WritePendingException;

    public ChunkedStream getEndPoint();

    public void setConnection(ChunkedStream var1);

    public void shutdownOutput22();

    public boolean isOptimizedForDirectBuffers();

    public void upgradeEndPoint(ChunkedStream var1);
}


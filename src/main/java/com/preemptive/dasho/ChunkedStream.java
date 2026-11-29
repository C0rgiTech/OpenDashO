package com.preemptive.dasho;

import com.preemptive.dasho.NetworkConnection;
import java.io.Closeable;
import java.nio.ByteBuffer;

public interface ChunkedStream
extends Closeable {
    public void fillInterested();

    public void invokeChannelInactive();

    public NetworkConnection getConnector();

    @Override
    public void close();

    public boolean isFillInterested();

    public static interface StreamListener {
        public void onOpened(ChunkedStream var1);

        public void onClosed(ChunkedStream var1);
    }

    public static interface ByteBufferConsumer {
        public void setAggregateBuffer(ByteBuffer var1);
    }

    public static interface ByteBufferSupplier {
        public ByteBuffer getAggregateBuffer();
    }
}


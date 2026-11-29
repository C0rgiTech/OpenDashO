package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.io.CloseableBuffer;
import java.net.InetAddress;

public interface HttpInetConnection
extends CloseableBuffer {
    public InetAddress getRemoteAddress();

    public int getRemotePort();
}

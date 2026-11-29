package com.preemptive.dasho;

import com.preemptive.dasho.CloseableBuffer;
import java.net.InetAddress;

public interface HttpInetConnection
extends CloseableBuffer {
    public InetAddress getRemoteAddress();

    public int getRemotePort();
}


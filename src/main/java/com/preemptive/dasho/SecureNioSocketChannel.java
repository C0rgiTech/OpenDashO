package com.preemptive.dasho;

import com.preemptive.dasho.ScheduledTaskExecutor;
import com.preemptive.dasho.SocketChannelEndPoint;
import java.nio.channels.SelectionKey;
import java.nio.channels.SocketChannel;
import org.eclipse.jetty.io.ManagedSelector;

public class SecureNioSocketChannel
extends SocketChannelEndPoint {
    public SecureNioSocketChannel(SocketChannel param1, ManagedSelector param2, SelectionKey param3, ScheduledTaskExecutor param4) {
        super(param1, param2, param3, param4);
    }
}


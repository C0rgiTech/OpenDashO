package com.preemptive.dasho;

import com.preemptive.dasho.HostPort2;
import com.preemptive.dasho.HttpContext;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;

public interface SocketConnector2 {
    public Socket createSocket(HttpContext var1) throws IOException;

    public Socket connectSocket(int var1, Socket var2, HostPort2 var3, InetSocketAddress var4, InetSocketAddress var5, HttpContext var6) throws IOException;
}


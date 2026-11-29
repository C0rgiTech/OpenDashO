package com.preemptive.dasho;

import com.preemptive.dasho.HostPort2;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.ManagedHttpClientConnection;
import com.preemptive.dasho.SocketOptions;
import java.io.IOException;
import java.net.InetSocketAddress;

public interface ConnectionUpgradeFactory {
    public void connectAndUpgrade(ManagedHttpClientConnection var1, HostPort2 var2, InetSocketAddress var3, int var4, SocketOptions var5, HttpContext var6) throws IOException;

    public void prepareUpgrade(ManagedHttpClientConnection var1, HostPort2 var2, HttpContext var3) throws IOException;
}


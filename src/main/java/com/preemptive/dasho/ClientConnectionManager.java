package com.preemptive.dasho;

import com.preemptive.dasho.CheckedFuture;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpMessageExchange;
import com.preemptive.dasho.HttpRouteImpl;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

public interface ClientConnectionManager {
    public CheckedFuture createPoolEntryFuture(HttpRouteImpl var1, Object var2);

    public void releaseConnection(HttpMessageExchange var1, Object var2, long var3, TimeUnit var5);

    public void releasePoolEntry(HttpMessageExchange var1, HttpRouteImpl var2, int var3, HttpContext var4) throws IOException;

    public void routeComplete(HttpMessageExchange var1, HttpRouteImpl var2, HttpContext var3) throws IOException;

    public void tunnelEstablished(HttpMessageExchange var1, HttpRouteImpl var2, HttpContext var3) throws IOException;

    public void closeIdleConnections(long var1, TimeUnit var3);

    public void closeExpiredConnections();

    public void closeExpiredConnections2();
}


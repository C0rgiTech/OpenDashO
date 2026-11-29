package com.preemptive.dasho.support.io;

import com.preemptive.dasho.support.concurrent.BlockingPromiseExchange;
import com.preemptive.dasho.support.concurrent.CacheRemovalListener;
import com.preemptive.dasho.support.collections.CacheValueLoader;
import com.preemptive.dasho.support.http.HttpRouteImpl;
import com.preemptive.dasho.support.http.ManagedHttpClientConnection;
import com.preemptive.dasho.support.http.PooledConnectionEntry;
import com.preemptive.dasho.support.logging.ProgressEventListener;
import com.preemptive.dasho.bytecode.analysis.TypeResolverRegistry;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

public class ChannelFactory
extends BlockingPromiseExchange<HttpRouteImpl, ManagedHttpClientConnection, PooledConnectionEntry> {
    private static final AtomicLong ID_COUNTER = new AtomicLong();
    private final ProgressEventListener logger = TypeResolverRegistry.getResolver(ChannelFactory.class);
    private final long connectTimeout;
    private final TimeUnit connectTimeoutUnit;

    public ChannelFactory(CacheValueLoader<HttpRouteImpl, ManagedHttpClientConnection> param1, int param2, int param3, long param4, TimeUnit param6) {
        super(param1, param2, param3);
        this.connectTimeout = param4;
        this.connectTimeoutUnit = param6;
    }

    @Override
    public PooledConnectionEntry createChannelFor(HttpRouteImpl param1, ManagedHttpClientConnection param2) {
        return this.createChannel(param1, param2);
    }

    public PooledConnectionEntry createChannel(HttpRouteImpl param1, ManagedHttpClientConnection param2) {
        String v3 = Long.toString(ID_COUNTER.getAndIncrement());
        return new PooledConnectionEntry(this.logger, v3, param1, param2, this.connectTimeout, this.connectTimeoutUnit);
    }

    public boolean isChannelOpen(PooledConnectionEntry param1) {
        if (((ManagedHttpClientConnection)param1.getConnection()).isClosed()) return false;
        return true;
    }

    @Override
    public void onPromiseCompleted(CacheRemovalListener<HttpRouteImpl, ManagedHttpClientConnection> param1) {
        super.onPromiseCompleted(param1);
    }

    @Override
    public void channelDisconnected(CacheRemovalListener<HttpRouteImpl, ManagedHttpClientConnection> param1) {
        super.channelDisconnected(param1);
    }
}

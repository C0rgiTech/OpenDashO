package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.CacheRemovalListener;
import com.preemptive.dasho.CacheValueLoader;
import com.preemptive.dasho.CaseInsensitiveLookup;
import com.preemptive.dasho.ChannelFactory;
import com.preemptive.dasho.CheckedFuture;
import com.preemptive.dasho.ClientConnectionManager;
import com.preemptive.dasho.ClientProtocolException;
import com.preemptive.dasho.ConnectionPoolProxy;
import com.preemptive.dasho.ConnectionUpgradeFactory;
import com.preemptive.dasho.HostPort2;
import com.preemptive.dasho.HostResolver2;
import com.preemptive.dasho.HttpClientFactory;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpMessageExchange;
import com.preemptive.dasho.HttpRouteImpl;
import com.preemptive.dasho.HttpSocketFactoryRegistry;
import com.preemptive.dasho.ItemRegistryBuilder;
import com.preemptive.dasho.ManagedHttpClientConnection;
import com.preemptive.dasho.MessageHandlingConfig;
import com.preemptive.dasho.PoolEntry;
import com.preemptive.dasho.PoolStatistics;
import com.preemptive.dasho.PooledConnectionEntry;
import com.preemptive.dasho.Preconditions3;
import com.preemptive.dasho.ProgressEventListener;
import com.preemptive.dasho.RecordCreator;
import com.preemptive.dasho.SchemePortResolver;
import com.preemptive.dasho.Shutdownable;
import com.preemptive.dasho.SocketConnector2;
import com.preemptive.dasho.SocketConnector3;
import com.preemptive.dasho.SocketFactoryRegistry;
import com.preemptive.dasho.SocketOptions;
import com.preemptive.dasho.TypeResolverRegistry;
import java.io.Closeable;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;

public class PoolingConnectionManager
implements ClientConnectionManager,
Shutdownable<HttpRouteImpl>,
Closeable {
    private final ProgressEventListener log = TypeResolverRegistry.getResolver(this.getClass());
    private final RoutePoolState poolState = new RoutePoolState();
    private final ChannelFactory connectionPool;
    private final ConnectionUpgradeFactory connectionOperator;
    private final AtomicBoolean closed;

    private static CaseInsensitiveLookup<SocketConnector2> createSocketFactoryRegistry() {
        CaseInsensitiveLookup v1 = ItemRegistryBuilder.create().put("http", SocketFactoryRegistry.getInstance()).put("https", (SocketFactoryRegistry)((Object)SocketConnector3.copy())).build();
        return (CaseInsensitiveLookup<SocketConnector2>)v1;
    }

    public PoolingConnectionManager() {
        this(PoolingConnectionManager.createSocketFactoryRegistry());
    }

    public PoolingConnectionManager(CaseInsensitiveLookup<SocketConnector2> param1) {
        this(param1, null, null);
    }

    public PoolingConnectionManager(CaseInsensitiveLookup<SocketConnector2> param1, RecordCreator<HttpRouteImpl, ManagedHttpClientConnection> param2, HostResolver2 param3) {
        this(param1, param2, null, param3, -1L, TimeUnit.MILLISECONDS);
    }

    public PoolingConnectionManager(CaseInsensitiveLookup<SocketConnector2> param1, RecordCreator<HttpRouteImpl, ManagedHttpClientConnection> param2, SchemePortResolver param3, HostResolver2 param4, long param5, TimeUnit param7) {
        this(new HttpSocketFactoryRegistry(param1, param3, param4), param2, param5, param7);
    }

    public PoolingConnectionManager(ConnectionUpgradeFactory param1, RecordCreator<HttpRouteImpl, ManagedHttpClientConnection> param2, long param3, TimeUnit param5) {
        this.connectionPool = new ChannelFactory(new ManagedConnectionFactory(this.poolState, param2), 2, 20, param3, param5);
        this.connectionPool.setBusyState(2000);
        this.connectionOperator = ArgumentAssertions.checkNotNull(param1, "HttpClientConnectionOperator");
        this.closed = new AtomicBoolean(false);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void finalize() throws Throwable {
        try {
            this.closeExpiredConnections2();
            super.finalize();
        }
        catch (Throwable v13) {
            super.finalize();
            throw v13;
        }
    }

    @Override
    public void close() {
        this.closeExpiredConnections2();
    }

    private final String formatRoute(HttpRouteImpl param1, Object param2) {
        StringBuilder v3 = new StringBuilder();
        v3.append("[route: ").append(param1).append("]");
        if (param2 != null) {
            v3.append("[state: ").append(param2).append("]");
        }
        return v3.toString();
    }

    private final String formatPoolStats(HttpRouteImpl param1) {
        StringBuilder v2 = new StringBuilder();
        PoolStatistics v3 = this.connectionPool.getResultQueue();
        PoolStatistics v4 = this.connectionPool.getResult(param1);
        v2.append("[total available: ").append(v3.getAvailableCount()).append("; ");
        v2.append("route allocated: ").append(v4.getLeasedCount() + v4.getAvailableCount());
        v2.append(" of ").append(v4.getMaxCount()).append("; ");
        v2.append("total allocated: ").append(v3.getLeasedCount() + v3.getAvailableCount());
        v2.append(" of ").append(v3.getMaxCount()).append("]");
        return v2.toString();
    }

    private final String formatPoolEntry(PooledConnectionEntry param1) {
        StringBuilder v2 = new StringBuilder();
        v2.append("[id: ").append(param1.getId()).append("]");
        v2.append("[route: ").append(param1.getRoute()).append("]");
        var v3 = param1.getState();
        if (v3 != null) {
            v2.append("[state: ").append(v3).append("]");
        }
        return v2.toString();
    }

    private final SocketOptions createPoolEntry(HostPort2 param1) {
        SocketOptions v2 = this.poolState.createPoolEntry(param1);
        if (v2 == null) {
            v2 = this.poolState.getPoolEntry();
        }
        if (v2 != null) return v2;
        return SocketOptions.defaults;
    }

    @Override
    public CheckedFuture createPoolEntryFuture(final HttpRouteImpl param1, Object param2) {
        ArgumentAssertions.checkNotNull(param1, "HTTP route");
        if (this.log.isProcessRunning()) {
            this.log.processData("Connection request: " + this.formatRoute(param1, param2) + this.formatPoolStats(param1));
        }
        Preconditions3.checkState(!this.closed.get(), "Connection pool shut down");
        final Future v3 = this.connectionPool.submit(param1, param2, null);
        return new CheckedFuture(){

            @Override
            public boolean isCancelled() {
                return v3.cancel(true);
            }

            public HttpMessageExchange get(long param12, TimeUnit param3) throws InterruptedException, ExecutionException, ClientProtocolException {
                HttpMessageExchange v4 = PoolingConnectionManager.this.getPoolEntryBlocking(v3, param12, param3);
                if (v4.hasRemaining()) {
                    HostPort2 v5 = param1.getLocalHost() != null ? param1.getLocalHost() : param1.getHost();
                    SocketOptions v6 = PoolingConnectionManager.this.createPoolEntry(v5);
                    v4.setReadTimeout(v6.getSoLinger());
                }
                return v4;
            }
        };
    }

    public HttpMessageExchange getPoolEntryBlocking(Future<PooledConnectionEntry> param1, long param2, TimeUnit param4) throws InterruptedException, ExecutionException, ClientProtocolException {
        try {
            PooledConnectionEntry v5 = param1.get(param2, param4);
            if (v5 == null) throw new ExecutionException(new CancellationException("Operation cancelled"));
            if (!param1.isCancelled()) {
                Preconditions3.checkState(v5.getConnection() != null, "Pool entry with no connection");
                if (this.log.isProcessRunning()) {
                    this.log.processData("Connection leased: " + this.formatPoolEntry(v5) + this.formatPoolStats((HttpRouteImpl)v5.getRoute()));
                }
                return ConnectionPoolProxy.wrap(v5);
            }
            throw new ExecutionException(new CancellationException("Operation cancelled"));
        }
        catch (TimeoutException timeoutException) {
            throw new ClientProtocolException("Timeout waiting for connection from pool");
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void releaseConnection(HttpMessageExchange param1, Object param2, long param3, TimeUnit param5) {
        ArgumentAssertions.checkNotNull(param1, "Managed connection");
        synchronized (param1) {
            PooledConnectionEntry v6 = ConnectionPoolProxy.poolOf(param1);
            if (v6 != null) {
                ManagedHttpClientConnection v7;
                v7 = (ManagedHttpClientConnection)v6.getConnection();
                    try {
                        if (v7.hasRemaining()) {
                            TimeUnit v8 = param5 == null ? TimeUnit.MILLISECONDS : param5;
                            v6.setState(param2);
                            v6.updateExpiry(param3, v8);
                            if (this.log.isProcessRunning()) {
                                String v9 = param3 > 0L ? "for " + (double)v8.toMillis(param3) / 1000.0 + " seconds" : "indefinitely";
                                this.log.processData("Connection " + this.formatPoolEntry(v6) + " can be kept alive " + v9);
                            }
                            v7.setReadTimeout(0);
                        }
                    }
                    catch (Throwable v103) {
                        this.connectionPool.completePromiseWith(v6, v7.hasRemaining() && v6.isClosed());
                        if (this.log.isProcessRunning()) {
                            this.log.processData("Connection released: " + this.formatPoolEntry(v6) + this.formatPoolStats((HttpRouteImpl)v6.getRoute()));
                        }
                        throw v103;
                    }
                    this.connectionPool.completePromiseWith(v6, v7.hasRemaining() && v6.isClosed());
                    if (!this.log.isProcessRunning()) return;
                    this.log.processData("Connection released: " + this.formatPoolEntry(v6) + this.formatPoolStats((HttpRouteImpl)v6.getRoute()));
                    return;
            }
            return;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void releasePoolEntry(HttpMessageExchange param1, HttpRouteImpl param2, int param3, HttpContext param4) throws IOException {
        HostPort2 v5;
        ManagedHttpClientConnection v7;
        ArgumentAssertions.checkNotNull(param1, "Managed Connection");
        ArgumentAssertions.checkNotNull(param2, "HTTP route");
        synchronized (param1) {
            PooledConnectionEntry v6 = ConnectionPoolProxy.unwrapPool(param1);
            v7 = (ManagedHttpClientConnection)v6.getConnection();
            // MONITOREXIT @DISABLED, blocks:[0, 1] lbl9 : MonitorExitStatement: MONITOREXIT : param1
            v5 = param2.getLocalHost() != null ? param2.getLocalHost() : param2.getHost();
        }
        this.connectionOperator.connectAndUpgrade(v7, v5, param2.getLocalSocketAddress(), param3, this.createPoolEntry(v5), param4);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void routeComplete(HttpMessageExchange param1, HttpRouteImpl param2, HttpContext param3) throws IOException {
        ManagedHttpClientConnection v5;
        ArgumentAssertions.checkNotNull(param1, "Managed Connection");
        ArgumentAssertions.checkNotNull(param2, "HTTP route");
        synchronized (param1) {
            PooledConnectionEntry v4 = ConnectionPoolProxy.unwrapPool(param1);
            v5 = (ManagedHttpClientConnection)v4.getConnection();
        }
        this.connectionOperator.prepareUpgrade(v5, param2.getHost(), param3);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void tunnelEstablished(HttpMessageExchange param1, HttpRouteImpl param2, HttpContext param3) throws IOException {
        ArgumentAssertions.checkNotNull(param1, "Managed Connection");
        ArgumentAssertions.checkNotNull(param2, "HTTP route");
        synchronized (param1) {
            PooledConnectionEntry v4 = ConnectionPoolProxy.unwrapPool(param1);
            v4.markClosed();
            return;
        }
    }

    @Override
    public void closeExpiredConnections2() {
        if (!this.closed.compareAndSet(false, true)) return;
        this.log.processData("Connection manager is shutting down");
        try {
            this.connectionPool.channelDisconnected(new CacheRemovalListener<HttpRouteImpl, ManagedHttpClientConnection>(){

                @Override
                public void onPromiseReady(PoolEntry<HttpRouteImpl, ManagedHttpClientConnection> param1) {
                    block2: {
                        ManagedHttpClientConnection v2 = param1.getConnection();
                        if (v2 == null) break block2;
                        try {
                            v2.shutdownConnection();
                        }
                        catch (IOException v3) {
                            if (!PoolingConnectionManager.this.log.isProcessRunning()) break block2;
                            PoolingConnectionManager.this.log.processFailure("I/O exception shutting down connection", v3);
                        }
                    }
                }
            });
            this.connectionPool.drainQueue();
        }
        catch (IOException v1) {
            this.log.processFailure("I/O exception shutting down connection manager", v1);
        }
        this.log.processData("Connection manager shut down");
    }

    @Override
    public void closeIdleConnections(long param1, TimeUnit param3) {
        if (this.log.isProcessRunning()) {
            this.log.processData("Closing connections idle longer than " + param1 + " " + (Object)((Object)param3));
        }
        this.connectionPool.awaitTermination(param1, param3);
    }

    @Override
    public void closeExpiredConnections() {
        this.log.processData("Closing expired connections");
        this.connectionPool.closeExchange();
    }

    public void setValidateAfterInactivity(int param1) {
        this.connectionPool.setMaxWaiters(param1);
    }

    public void setDefaultMaxPerRoute(int param1) {
        this.connectionPool.setWaitingCount(param1);
    }

    public void doRelease(SocketOptions param1) {
        this.poolState.setPoolEntry(param1);
    }

    public void setDefaultConnectionConfig(MessageHandlingConfig param1) {
        this.poolState.setConnectionConfig(param1);
    }

    public static class ManagedConnectionFactory
    implements CacheValueLoader<HttpRouteImpl, ManagedHttpClientConnection> {
        private final RoutePoolState poolState;
        private final RecordCreator<HttpRouteImpl, ManagedHttpClientConnection> connectionFactory;

        public ManagedConnectionFactory(RoutePoolState param1, RecordCreator<HttpRouteImpl, ManagedHttpClientConnection> param2) {
            this.poolState = param1 != null ? param1 : new RoutePoolState();
            this.connectionFactory = param2 != null ? param2 : HttpClientFactory.INSTANCE;
        }

        public ManagedHttpClientConnection bridge$createConnection(HttpRouteImpl param1) throws IOException {
            return this.createConnection(param1);
        }

        public ManagedHttpClientConnection createConnection(HttpRouteImpl param1) throws IOException {
            MessageHandlingConfig v2 = null;
            if (param1.getLocalHost() != null) {
                v2 = this.poolState.createConnectionConfig(param1.getLocalHost());
            }
            if (v2 == null) {
                v2 = this.poolState.createConnectionConfig(param1.getHost());
            }
            if (v2 == null) {
                v2 = this.poolState.getConnectionConfig();
            }
            if (v2 != null) return this.connectionFactory.createClient(param1, v2);
            v2 = MessageHandlingConfig.DEFAULT;
            return this.connectionFactory.createClient(param1, v2);
        }
    }

    public static class RoutePoolState {
        private final Map<HostPort2, SocketOptions> routePools = new ConcurrentHashMap<HostPort2, SocketOptions>();
        private final Map<HostPort2, MessageHandlingConfig> customConfigs = new ConcurrentHashMap<HostPort2, MessageHandlingConfig>();
        private volatile SocketOptions poolEntry;
        private volatile MessageHandlingConfig connectionConfig;

        public SocketOptions getPoolEntry() {
            return this.poolEntry;
        }

        public void setPoolEntry(SocketOptions param1) {
            this.poolEntry = param1;
        }

        public MessageHandlingConfig getConnectionConfig() {
            return this.connectionConfig;
        }

        public void setConnectionConfig(MessageHandlingConfig param1) {
            this.connectionConfig = param1;
        }

        public SocketOptions createPoolEntry(HostPort2 param1) {
            return this.routePools.get(param1);
        }

        public MessageHandlingConfig createConnectionConfig(HostPort2 param1) {
            return this.customConfigs.get(param1);
        }
    }

    public static ProgressEventListener access$getLog(PoolingConnectionManager inst) {
        return inst.log;
    }
}

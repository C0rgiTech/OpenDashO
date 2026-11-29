package com.preemptive.dasho;

import com.preemptive.dasho.HttpMessageExchange;
import com.preemptive.dasho.HttpRouteImpl;
import com.preemptive.dasho.ManagedHttpClientConnection;
import com.preemptive.dasho.PoolEntry;
import com.preemptive.dasho.ProgressEventListener;
import java.io.IOException;
import java.util.Date;
import java.util.concurrent.TimeUnit;

public class PooledConnectionEntry
extends PoolEntry<HttpRouteImpl, ManagedHttpClientConnection> {
    private final ProgressEventListener pool;
    private volatile boolean closed;

    public PooledConnectionEntry(ProgressEventListener param1, String param2, HttpRouteImpl param3, ManagedHttpClientConnection param4, long param5, TimeUnit param7) {
        super(param2, param3, param4, param5, param7);
        this.pool = param1;
    }

    public void markClosed() {
        this.closed = true;
    }

    public boolean isClosed() {
        return this.closed;
    }

    public void closeConnection() throws IOException {
        HttpMessageExchange v1 = (HttpMessageExchange)this.getConnection();
        v1.close();
    }

    public void releaseConnection() throws IOException {
        HttpMessageExchange v1 = (HttpMessageExchange)this.getConnection();
        v1.shutdownConnection();
    }

    @Override
    public boolean isExpired(long param1) {
        boolean v3 = super.isExpired(param1);
        if (v3 && this.pool.isProcessRunning()) {
            this.pool.processData("Connection " + this + " expired @ " + new Date(this.getExpiryAt()));
        }
        return v3;
    }

    @Override
    public boolean isReusable() {
        HttpMessageExchange v1 = (HttpMessageExchange)this.getConnection();
        if (v1.hasRemaining()) return false;
        return true;
    }

    @Override
    public void discard() {
        try {
            this.closeConnection();
        }
        catch (IOException v1) {
            this.pool.processFailure("I/O error closing connection", v1);
        }
    }
}


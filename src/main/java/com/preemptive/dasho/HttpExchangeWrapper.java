package com.preemptive.dasho;

import com.preemptive.dasho.Cancellable;
import com.preemptive.dasho.ClientConnectionManager;
import com.preemptive.dasho.HttpMessageExchange;
import com.preemptive.dasho.ProgressEventListener;
import com.preemptive.dasho.ReadableSource;
import java.io.Closeable;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class HttpExchangeWrapper
implements ReadableSource,
Cancellable,
Closeable {
    private final ProgressEventListener executor;
    private final ClientConnectionManager request;
    private final HttpMessageExchange exchange;
    private final AtomicBoolean released;
    private volatile boolean done;
    private volatile Object attribute;
    private volatile long timeoutMillis;
    private volatile TimeUnit timeUnit;

    public HttpExchangeWrapper(ProgressEventListener param1, ClientConnectionManager param2, HttpMessageExchange param3) {
        this.executor = param1;
        this.request = param2;
        this.exchange = param3;
        this.released = new AtomicBoolean(false);
    }

    public boolean isDone() {
        return this.done;
    }

    public void close2() {
        this.done = true;
    }

    public void shutdown() {
        this.done = false;
    }

    public void setAttribute(Object param1) {
        this.attribute = param1;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void setTimeout(long param1, TimeUnit param3) {
        HttpMessageExchange v4 = this.exchange;
        synchronized (v4) {
            this.timeoutMillis = param1;
            this.timeUnit = param3;
            return;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     * Converted monitor instructions to comments
     * Lifted jumps to return sites
     */
    private final void setReleaseOnClose(boolean param1) {
        block7: {
            if (!this.released.compareAndSet(false, true)) {
                return;
            }
            HttpMessageExchange v2 = this.exchange;
            synchronized (v2) {
                if (param1) {
                    this.request.releaseConnection(this.exchange, this.attribute, this.timeoutMillis, this.timeUnit);
                    return;
                }
                try {
                    this.exchange.close();
                    this.executor.processData("Connection discarded");
                }
                catch (IOException v3) {
                    if (this.executor.isProcessRunning()) {
                        this.executor.processFailure(v3.getMessage(), v3);
                    }
                    break block7;
                }
                this.request.releaseConnection(this.exchange, null, 0L, TimeUnit.MILLISECONDS);
                return;
            }
        }
        this.request.releaseConnection(this.exchange, null, 0L, TimeUnit.MILLISECONDS);
    }

    public void start() {
        this.setReleaseOnClose(this.done);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void abort() {
        if (!this.released.compareAndSet(false, true)) return;
        HttpMessageExchange v1 = this.exchange;
        synchronized (v1) {
            block11: {
                block8: {
                    block10: {
                        try {
                            try {
                                this.exchange.shutdownConnection();
                                this.executor.processData("Connection discarded");
                                break block8;
                            }
                            catch (IOException v2) {
                                if (this.executor.isProcessRunning()) {
                                    this.executor.processFailure(v2.getMessage(), v2);
                                }
                            }
                        }
                        catch (Throwable v32) {
                            break block10;
                        }
                        this.request.releaseConnection(this.exchange, null, 0L, TimeUnit.MILLISECONDS);
                        break block11;
                    }
                    this.request.releaseConnection(this.exchange, null, 0L, TimeUnit.MILLISECONDS);
                    throw new IllegalStateException();
                }
                this.request.releaseConnection(this.exchange, null, 0L, TimeUnit.MILLISECONDS);
            }
            return;
        }
    }

    @Override
    public boolean isCancelled() {
        boolean v1 = this.released.get();
        this.executor.processData("Cancelling request execution");
        this.abort();
        if (v1) return false;
        return true;
    }

    public boolean isClosed() {
        return this.released.get();
    }

    @Override
    public void close() throws IOException {
        this.setReleaseOnClose(false);
    }
}


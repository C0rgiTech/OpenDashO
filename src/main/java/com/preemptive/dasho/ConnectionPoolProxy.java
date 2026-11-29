package com.preemptive.dasho;

import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpEntityEnclosingRequest;
import com.preemptive.dasho.HttpMessageExchange;
import com.preemptive.dasho.HttpResponse;
import com.preemptive.dasho.HttpResponse3;
import com.preemptive.dasho.InvalidStateException;
import com.preemptive.dasho.ManagedHttpClientConnection;
import com.preemptive.dasho.ParseException;
import com.preemptive.dasho.PooledConnectionEntry;
import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import javax.net.ssl.SSLSession;

public class ConnectionPoolProxy
implements ManagedHttpClientConnection,
HttpContext {
    private volatile PooledConnectionEntry pool;

    public ConnectionPoolProxy(PooledConnectionEntry param1) {
        this.pool = param1;
    }

    public final PooledConnectionEntry getPool() {
        return this.pool;
    }

    public final PooledConnectionEntry pool() {
        PooledConnectionEntry v1 = this.pool;
        this.pool = null;
        return v1;
    }

    public final ManagedHttpClientConnection channel() {
        PooledConnectionEntry v1 = this.pool;
        if (v1 == null) {
            return null;
        }
        return (ManagedHttpClientConnection)v1.getConnection();
    }

    public final ManagedHttpClientConnection unwrapChannel() {
        ManagedHttpClientConnection v1 = this.channel();
        if (v1 == null) {
            throw new InvalidStateException();
        }
        return v1;
    }

    @Override
    public void close() throws IOException {
        PooledConnectionEntry v1 = this.pool;
        if (v1 != null) {
            v1.closeConnection();
        }
    }

    @Override
    public void shutdownConnection() throws IOException {
        PooledConnectionEntry v1 = this.pool;
        if (v1 != null) {
            v1.releaseConnection();
        }
    }

    @Override
    public boolean hasRemaining() {
        boolean bl;
        PooledConnectionEntry v1 = this.pool;
        if (v1 != null) {
            bl = !v1.isReusable();
        }
        bl = false;
        return bl;
    }

    @Override
    public boolean isClosed() {
        ManagedHttpClientConnection v1 = this.channel();
        if (v1 == null) return true;
        boolean bl = v1.isClosed();
        return bl;
    }

    @Override
    public void setReadTimeout(int param1) {
        this.unwrapChannel().setReadTimeout(param1);
    }

    @Override
    public void bind(Socket param1) throws IOException {
        this.unwrapChannel().bind(param1);
    }

    @Override
    public Socket getSocket() {
        return this.unwrapChannel().getSocket();
    }

    @Override
    public SSLSession getSSLSession() {
        return this.unwrapChannel().getSSLSession();
    }

    @Override
    public boolean isResponseAvailable(int param1) throws IOException {
        return this.unwrapChannel().isResponseAvailable(param1);
    }

    @Override
    public void receiveResponseEntity(HttpResponse3 param1) throws ParseException, IOException {
        this.unwrapChannel().receiveResponseEntity(param1);
    }

    @Override
    public void sendRequestEntity(HttpEntityEnclosingRequest param1) throws ParseException, IOException {
        this.unwrapChannel().sendRequestEntity(param1);
    }

    @Override
    public HttpResponse receiveResponseHeader() throws ParseException, IOException {
        return this.unwrapChannel().receiveResponseHeader();
    }

    @Override
    public void receiveResponseEntity(HttpResponse param1) throws ParseException, IOException {
        this.unwrapChannel().receiveResponseEntity(param1);
    }

    @Override
    public void flush() throws IOException {
        this.unwrapChannel().flush();
    }

    @Override
    public InetAddress getRemoteAddress() {
        return this.unwrapChannel().getRemoteAddress();
    }

    @Override
    public int getRemotePort() {
        return this.unwrapChannel().getRemotePort();
    }

    @Override
    public Object getAttribute(String param1) {
        ManagedHttpClientConnection v2 = this.unwrapChannel();
        return v2 instanceof HttpContext ? ((HttpContext)((Object)v2)).getAttribute(param1) : null;
    }

    @Override
    public void setAttribute(String param1, Object param2) {
        ManagedHttpClientConnection v3 = this.unwrapChannel();
        if (v3 instanceof HttpContext) {
            ((HttpContext)((Object)v3)).setAttribute(param1, param2);
        }
    }

    public String toString() {
        StringBuilder v1 = new StringBuilder("CPoolProxy{");
        ManagedHttpClientConnection v2 = this.channel();
        if (v2 != null) {
            v1.append(v2);
        } else {
            v1.append("detached");
        }
        v1.append('}');
        return v1.toString();
    }

    public static HttpMessageExchange wrap(PooledConnectionEntry param0) {
        return new ConnectionPoolProxy(param0);
    }

    private static ConnectionPoolProxy newProxy(HttpMessageExchange param0) {
        if (!ConnectionPoolProxy.class.isInstance(param0)) {
            throw new IllegalStateException("Unexpected connection proxy class: " + param0.getClass());
        }
        return (ConnectionPoolProxy)ConnectionPoolProxy.class.cast(param0);
    }

    public static PooledConnectionEntry unwrapPool(HttpMessageExchange param0) {
        PooledConnectionEntry v1 = ConnectionPoolProxy.newProxy(param0).getPool();
        if (v1 == null) {
            throw new InvalidStateException();
        }
        return v1;
    }

    public static PooledConnectionEntry poolOf(HttpMessageExchange param0) {
        return ConnectionPoolProxy.newProxy(param0).pool();
    }
}


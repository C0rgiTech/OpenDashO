package com.preemptive.dasho;

import com.preemptive.dasho.ContentLengthStrategy;
import com.preemptive.dasho.DefaultBHttpClientConnection;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpResponse;
import com.preemptive.dasho.HttpResponse3;
import com.preemptive.dasho.ManagedHttpClientConnection;
import com.preemptive.dasho.MessageConstraints;
import com.preemptive.dasho.MessageReaderFactory;
import com.preemptive.dasho.MessageWriterFactory;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.Socket;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CharsetEncoder;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocket;

public class DefaultHttpConnection
extends DefaultBHttpClientConnection
implements ManagedHttpClientConnection,
HttpContext {
    private final String host;
    private final Map<String, Object> attributes;
    private volatile boolean shutdown;

    public DefaultHttpConnection(String param1, int param2, int param3, CharsetDecoder param4, CharsetEncoder param5, MessageConstraints param6, ContentLengthStrategy param7, ContentLengthStrategy param8, MessageWriterFactory<HttpResponse3> param9, MessageReaderFactory<HttpResponse> param10) {
        super(param2, param3, param4, param5, param6, param7, param8, param9, param10);
        this.host = param1;
        this.attributes = new ConcurrentHashMap<String, Object>();
    }

    public String getHost() {
        return this.host;
    }

    @Override
    public void shutdownConnection() throws IOException {
        this.shutdown = true;
        super.shutdownConnection();
    }

    @Override
    public Object getAttribute(String param1) {
        return this.attributes.get(param1);
    }

    @Override
    public void setAttribute(String param1, Object param2) {
        this.attributes.put(param1, param2);
    }

    @Override
    public void bind(Socket param1) throws IOException {
        if (this.shutdown) {
            param1.close();
            throw new InterruptedIOException("Connection already shutdown");
        }
        super.bind(param1);
    }

    @Override
    public Socket getSocket() {
        return super.getSocket();
    }

    @Override
    public SSLSession getSSLSession() {
        Socket v1 = super.getSocket();
        if (!(v1 instanceof SSLSocket)) return null;
        SSLSession sSLSession = ((SSLSocket)v1).getSession();
        return sSLSession;
    }
}


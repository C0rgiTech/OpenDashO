package com.preemptive.dasho;

import com.preemptive.dasho.AbstractConnectionFactory;
import com.preemptive.dasho.ChannelHandlerContext;
import com.preemptive.dasho.ChunkedStream;
import com.preemptive.dasho.ConnectionFactory;
import com.preemptive.dasho.Connector;
import com.preemptive.dasho.HttpVersion;
import com.preemptive.dasho.NetworkConnection;
import com.preemptive.dasho.SslConnection;
import com.preemptive.dasho.SslContextFactory;
import java.util.Collection;
import java.util.Objects;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.SSLSession;
import org.eclipse.jetty.io.ssl.SslHandshakeListener;
import org.eclipse.jetty.util.annotation.Name;
import org.eclipse.jetty.util.component.ContainerLifeCycle;

public class SslConnectionFactory
extends AbstractConnectionFactory
implements ConnectionFactory.Detecting {
    private final SslContextFactory sslContextFactory;
    private final String nextProtocol;
    private boolean directBuffersForEncryption = false;
    private boolean directBuffersForDecryption = false;

    public SslConnectionFactory() {
        this(HttpVersion.HTTP_1_1.asString());
    }

    public SslConnectionFactory(@Name(value="next") String param1) {
        this(null, param1);
    }

    public SslConnectionFactory(@Name(value="sslContextFactory") SslContextFactory param1, @Name(value="next") String param2) {
        super("SSL");
        this.sslContextFactory = param1 == null ? new SslContextFactory.SniKeyManager() : param1;
        this.nextProtocol = param2;
        this.addBean(this.sslContextFactory);
    }

    public boolean isDirectBuffersForEncryption() {
        return this.directBuffersForDecryption;
    }

    public boolean isDirectBuffersForDecryption() {
        return this.directBuffersForEncryption;
    }

    public String getNextProtocol() {
        return this.nextProtocol;
    }

    @Override
    public void doStart() throws Exception {
        super.doStart();
        SSLEngine v1 = this.sslContextFactory.newSslEngine();
        v1.setUseClientMode(false);
        SSLSession v2 = v1.getSession();
        if (v2.getPacketBufferSize() > this.getInputBufferSize()) {
            this.setInputBufferSize(v2.getPacketBufferSize());
        }
    }

    @Override
    public ChunkedStream newConnection(Connector param1, NetworkConnection param2) {
        SSLEngine v3 = this.sslContextFactory.newSslEngineForAddress(param2.getRemoteSocketAddress());
        v3.setUseClientMode(false);
        SslConnection v4 = this.newSslConnection(param1, param2, v3);
        v4.setCloseMessageAllowed(this.sslContextFactory.isRenegotiationAllowed());
        v4.setFlushStatus(this.sslContextFactory.getSslSessionTimeout());
        this.newConnection(v4, param1, param2);
        ConnectionFactory v5 = param1.getConnectionFactoryByName(this.nextProtocol);
        SslConnection.SslEndPoint v6 = v4.getSslEndPoint();
        ChunkedStream v7 = v5.newConnection(param1, v6);
        v6.setConnection(v7);
        return v4;
    }

    public SslConnection newSslConnection(Connector param1, NetworkConnection param2, SSLEngine param3) {
        return new SslConnection(param1.getDefaultConnectionFactory(), param1.getExecutor(), param2, param3, this.isDirectBuffersForDecryption(), this.isDirectBuffersForEncryption());
    }

    @Override
    public ChannelHandlerContext newConnection(ChannelHandlerContext param1, Connector param2, NetworkConnection param3) {
        if (param1 instanceof SslConnection) {
            SslConnection v4 = (SslConnection)param1;
            if (param2 instanceof ContainerLifeCycle) {
                ContainerLifeCycle v5 = (ContainerLifeCycle)((Object)param2);
                Collection<SslHandshakeListener> collection = v5.getBeans(SslHandshakeListener.class);
                Objects.requireNonNull(v4);
                collection.forEach(v4::addHandshakeListener);
            }
            Collection<SslHandshakeListener> collection = this.getBeans(SslHandshakeListener.class);
            Objects.requireNonNull(v4);
            collection.forEach(v4::addHandshakeListener);
        }
        return super.newConnection(param1, param2, param3);
    }

    @Override
    public String toString() {
        return String.format("%s@%x{%s->%s}", this.getClass().getSimpleName(), this.hashCode(), this.getProtocol(), this.nextProtocol);
    }
}


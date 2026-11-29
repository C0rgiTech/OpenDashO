package com.preemptive.dasho;

import com.preemptive.dasho.AbstractNetworkConnector;
import com.preemptive.dasho.ByteBufferPool;
import com.preemptive.dasho.ChunkedStream;
import com.preemptive.dasho.ConnectionFactory;
import com.preemptive.dasho.HttpConnectionFactory2;
import com.preemptive.dasho.JettyHttpServer;
import com.preemptive.dasho.NetworkConnection;
import com.preemptive.dasho.ScheduledTaskExecutor;
import com.preemptive.dasho.SecureNioSocketChannel;
import com.preemptive.dasho.SelectorManager;
import com.preemptive.dasho.SocketChannelEndPoint;
import com.preemptive.dasho.StreamRedirector;
import java.io.Closeable;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketAddress;
import java.net.SocketException;
import java.nio.channels.SelectableChannel;
import java.nio.channels.SelectionKey;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.EventListener;
import java.util.Iterator;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicReference;
import org.eclipse.jetty.io.ManagedSelector;
import org.eclipse.jetty.util.annotation.ManagedAttribute;
import org.eclipse.jetty.util.annotation.ManagedObject;
import org.eclipse.jetty.util.annotation.Name;

@ManagedObject(value="HTTP connector using NIO ByteChannels and Selectors")
public class ServerConnector
extends AbstractNetworkConnector {
    private final SelectorManager acceptChannel;
    private final AtomicReference<Closeable> selectorManager = new AtomicReference();
    private volatile ServerSocketChannel acceptors;
    private volatile boolean executor = false;
    private volatile int acceptQueue = -1;
    private volatile int lowResources = 0;
    private volatile boolean accepting = true;
    private volatile boolean port = true;
    private volatile int host = -1;
    private volatile int idleTimeout = -1;

    public ServerConnector(@Name(value="server") JettyHttpServer param1) {
        this(param1, null, null, null, -1, -1, new HttpConnectionFactory2());
    }

    public ServerConnector(@Name(value="server") JettyHttpServer param1, @Name(value="executor") Executor param2, @Name(value="scheduler") ScheduledTaskExecutor param3, @Name(value="bufferPool") ByteBufferPool param4, @Name(value="acceptors") int param5, @Name(value="selectors") int param6, ConnectionFactory ... param7) {
        super(param1, param2, param3, param4, param5, param7);
        this.acceptChannel = this.newAcceptor(this.getExecutor(), this.getScheduler(), param6);
        this.addBean(this.acceptChannel, true);
        this.setIdleTimeout(-2);
    }

    public SelectorManager newAcceptor(Executor param1, ScheduledTaskExecutor param2, int param3) {
        return new Acceptor(param1, param2, param3);
    }

    @Override
    public void doStart() throws Exception {
        Iterator<EventListener> v1 = this.getBeans(EventListener.class).iterator();
        while (true) {
            if (!v1.hasNext()) {
                super.doStart();
                if (this.getAcceptQueueSize() != 0) return;
                this.acceptors.configureBlocking(false);
                this.selectorManager.set(this.acceptChannel.register(this.acceptors));
                return;
            }
            EventListener v2 = v1.next();
            this.acceptChannel.addEventListener(v2);
        }
    }

    @Override
    public void doStop22() throws Exception {
        super.doStop22();
        Iterator<EventListener> v1 = this.getBeans(EventListener.class).iterator();
        while (v1.hasNext()) {
            EventListener v2 = v1.next();
            this.acceptChannel.removeEventListener(v2);
        }
        return;
    }

    @Override
    public boolean isAccepting() {
        ServerSocketChannel v1 = this.acceptors;
        if (v1 == null) return false;
        if (!v1.isOpen()) return false;
        return true;
    }

    public boolean isOpen() {
        return this.executor;
    }

    @Override
    public void close2() throws IOException {
        if (this.acceptors == null) {
            this.acceptors = this.getServerChannel();
            this.acceptors.configureBlocking(true);
            this.acceptQueue = this.acceptors.socket().getLocalPort();
            if (this.acceptQueue <= 0) {
                throw new IOException("Server channel not bound");
            }
        } else {
            return;
        }
        this.addBean(this.acceptors);
    }

    public ServerSocketChannel getServerChannel() throws IOException {
        Object v2;
        ServerSocketChannel v1 = null;
        if (this.isOpen()) {
            v2 = System.inheritedChannel();
            if (v2 instanceof ServerSocketChannel) {
                v1 = (ServerSocketChannel)v2;
            } else {
                LOG.debug2("Unable to use System.inheritedChannel() [{}]. Trying a new ServerSocketChannel at {}:{}", v2, this.getHost(), this.getPort());
            }
        }
        if (v1 != null) return v1;
        v2 = this.getHost() == null ? new InetSocketAddress(this.getPort()) : new InetSocketAddress(this.getHost(), this.getPort());
        v1 = ServerSocketChannel.open();
        try {
            v1.socket().setReuseAddress(this.isLowOnResources());
            v1.socket().bind((SocketAddress)v2, this.getAcceptorCount());
            return v1;
        }
        catch (Throwable v3) {
            StreamRedirector.closeQuietly(v1);
            throw new IOException("Failed to bind to " + v2, v3);
        }
    }

    @Override
    public void close() {
        super.close();
        ServerSocketChannel v1 = this.acceptors;
        this.acceptors = null;
        if (v1 != null) {
            this.removeBean(v1);
            if (v1.isOpen()) {
                try {
                    v1.close();
                }
                catch (IOException v2) {
                    LOG.debug(v2);
                }
            }
        }
        this.acceptQueue = -2;
    }

    @Override
    public void setAcceptQueueSize(int param1) throws IOException {
        ServerSocketChannel v2 = this.acceptors;
        if (v2 != null && v2.isOpen()) {
            SocketChannel v3 = v2.accept();
            this.accepted(v3);
        }
    }

    private final void accepted(SocketChannel param1) throws IOException {
        param1.configureBlocking(false);
        Socket v2 = param1.socket();
        this.configureSocket(v2);
        this.acceptChannel.accept(param1);
    }

    public void configureSocket(Socket param1) {
        try {
            param1.setTcpNoDelay(this.port);
            if (this.host > -1) {
                param1.setReceiveBufferSize(this.host);
            }
            if (this.idleTimeout <= -1) return;
            param1.setSendBufferSize(this.idleTimeout);
            return;
        }
        catch (SocketException v2) {
            LOG.fatal(v2);
        }
    }

    @Override
    @ManagedAttribute(value="local port")
    public int getAcceptQueueSize() {
        return this.acceptQueue;
    }

    public SocketChannelEndPoint createEndPoint(SocketChannel param1, ManagedSelector param2, SelectionKey param3) throws IOException {
        SecureNioSocketChannel v4 = new SecureNioSocketChannel(param1, param2, param3, this.getScheduler());
        v4.setCreatedTime(this.getIdleTimeout());
        return v4;
    }

    @ManagedAttribute(value="Accept Queue size")
    public int getAcceptorCount() {
        return this.lowResources;
    }

    @ManagedAttribute(value="Server Socket SO_REUSEADDR")
    public boolean isLowOnResources() {
        return this.accepting;
    }

    protected class Acceptor
    extends SelectorManager {
        public Acceptor(Executor param2, ScheduledTaskExecutor param3, int param4) {
            super(param2, param3, param4);
        }

        @Override
        public void unregister(SelectableChannel param1) throws IOException {
            ServerConnector.this.accepted((SocketChannel)param1);
        }

        public SocketChannelEndPoint createEndPoint(SelectableChannel param1, ManagedSelector param2, SelectionKey param3) throws IOException {
            return ServerConnector.this.createEndPoint((SocketChannel)param1, param2, param3);
        }

        @Override
        public NetworkConnection createConnection(SelectableChannel param1, ManagedSelector param2, SelectionKey param3) throws IOException {
            return ServerConnector.this.createEndPoint((SocketChannel)param1, param2, param3);
        }

        @Override
        public ChunkedStream newConnection(SelectableChannel param1, NetworkConnection param2, Object param3) throws IOException {
            return ServerConnector.this.getDefaultProtocol().newConnection(ServerConnector.this, param2);
        }

        @Override
        public void acceptedConnection(NetworkConnection param1) {
            super.acceptedConnection(param1);
            ServerConnector.this.addConnection(param1);
        }

        @Override
        public void rejectedConnection(NetworkConnection param1) {
            ServerConnector.this.removeConnection(param1);
            super.rejectedConnection(param1);
        }

        @Override
        public String toString() {
            return String.format("SelectorManager@%s", ServerConnector.this);
        }
    }
}


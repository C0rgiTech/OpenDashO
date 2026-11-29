package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.ConnectTimeoutException;
import com.preemptive.dasho.ConnectionUpgradeFactory;
import com.preemptive.dasho.DefaultHostResolver;
import com.preemptive.dasho.DefaultPortResolver;
import com.preemptive.dasho.HostPort2;
import com.preemptive.dasho.HostResolver2;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.ManagedHttpClientConnection;
import com.preemptive.dasho.ProgressEventListener;
import com.preemptive.dasho.RequestConfig;
import com.preemptive.dasho.SchemePortResolver;
import com.preemptive.dasho.SocketConnector;
import com.preemptive.dasho.SocketConnector2;
import com.preemptive.dasho.SocketOptions;
import com.preemptive.dasho.StringFunction;
import com.preemptive.dasho.TypeResolverRegistry;
import com.preemptive.dasho.UnsupportedSchemeException;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NoRouteToHostException;
import java.net.Socket;
import java.net.SocketTimeoutException;

public class HttpSocketFactoryRegistry
implements ConnectionUpgradeFactory {
    private final ProgressEventListener logger = TypeResolverRegistry.getResolver(this.getClass());
    private final StringFunction<SocketConnector2> socketFactoryRegistry;
    private final SchemePortResolver connectionManager;
    private final HostResolver2 httpClientConfig;

    public HttpSocketFactoryRegistry(StringFunction<SocketConnector2> param1, SchemePortResolver param2, HostResolver2 param3) {
        ArgumentAssertions.checkNotNull(param1, "Socket factory registry");
        this.socketFactoryRegistry = param1;
        this.connectionManager = param2 != null ? param2 : DefaultPortResolver.INSTANCE;
        this.httpClientConfig = param3 != null ? param3 : DefaultHostResolver.INSTANCE;
    }

    private final StringFunction<SocketConnector2> getRegistry(HttpContext param1) {
        StringFunction<SocketConnector2> v2 = (StringFunction<SocketConnector2>)param1.getAttribute("http.socket-factory-registry");
        if (v2 == null) {
            v2 = this.socketFactoryRegistry;
        }
        return v2;
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void connectAndUpgrade(ManagedHttpClientConnection param1, HostPort2 param2, InetSocketAddress param3, int param4, SocketOptions param5, HttpContext param6) throws IOException {
        InetAddress[] inetAddressArray;
        StringFunction<SocketConnector2> v7 = this.getRegistry(param6);
        SocketConnector2 v8 = v7.lookup(param2.getScheme());
        if (v8 == null) {
            throw new UnsupportedSchemeException(param2.getScheme() + " protocol is not supported");
        }
        if (param2.getAddress() != null) {
            InetAddress[] inetAddressArray2 = new InetAddress[1];
            inetAddressArray = inetAddressArray2;
            inetAddressArray2[0] = param2.getAddress();
        } else {
            inetAddressArray = this.httpClientConfig.resolveHost(param2.getHost());
        }
        InetAddress[] v9 = inetAddressArray;
        int v10 = this.connectionManager.getPort(param2);
        int v11 = 0;
        while (v11 < v9.length) {
            InetSocketAddress v16;
            block14: {
                int v15;
                InetAddress v12 = v9[v11];
                boolean v13 = v11 == v9.length - 1;
                Socket v14 = v8.createSocket(param6);
                v14.setSoTimeout(param5.getSoLinger());
                v14.setReuseAddress(param5.isReuseAddress());
                v14.setTcpNoDelay(param5.isTcpNoDelay());
                v14.setKeepAlive(param5.isKeepAlive());
                if (param5.getReceiveBufferSize() > 0) {
                    v14.setReceiveBufferSize(param5.getReceiveBufferSize());
                }
                if (param5.getSendBufferSize() > 0) {
                    v14.setSendBufferSize(param5.getSendBufferSize());
                }
                if ((v15 = param5.getSoTimeout()) >= 0) {
                    v14.setSoLinger(true, v15);
                }
                param1.bind(v14);
                v16 = new InetSocketAddress(v12, v10);
                if (this.logger.isProcessRunning()) {
                    this.logger.processData("Connecting to " + v16);
                }
                try {
                    v14 = v8.connectSocket(param4, v14, param2, v16, param3, param6);
                    param1.bind(v14);
                    if (!this.logger.isProcessRunning()) return;
                    this.logger.processData("Connection established " + param1);
                    return;
                }
                catch (NoRouteToHostException v17) {
                    if (v13) {
                        throw v17;
                    }
                }
                catch (SocketTimeoutException v17) {
                    if (!v13) break block14;
                    throw new ConnectTimeoutException(v17, param2, v9);
                }
            }
            if (this.logger.isProcessRunning()) {
                this.logger.processData("Connect to " + v16 + " timed out. " + "Connection will be retried using another IP address");
            }
            ++v11;
        }
    }

    @Override
    public void prepareUpgrade(ManagedHttpClientConnection param1, HostPort2 param2, HttpContext param3) throws IOException {
        RequestConfig v4 = RequestConfig.adapt(param3);
        StringFunction<SocketConnector2> v5 = this.getRegistry(v4);
        SocketConnector2 v6 = v5.lookup(param2.getScheme());
        if (v6 == null) {
            throw new UnsupportedSchemeException(param2.getScheme() + " protocol is not supported");
        }
        if (!(v6 instanceof SocketConnector)) {
            throw new UnsupportedSchemeException(param2.getScheme() + " protocol does not support connection upgrade");
        }
        SocketConnector v7 = (SocketConnector)v6;
        Socket v8 = param1.getSocket();
        int v9 = this.connectionManager.getPort(param2);
        v8 = v7.connectToHost(v8, param2.getHost(), v9, param3);
        param1.bind(v8);
    }
}


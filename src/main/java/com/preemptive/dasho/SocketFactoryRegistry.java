package com.preemptive.dasho;

import com.preemptive.dasho.HostPort2;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.SocketConnector2;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;

public class SocketFactoryRegistry
implements SocketConnector2 {
    public static final SocketFactoryRegistry INSTANCE = new SocketFactoryRegistry();

    public static SocketFactoryRegistry getInstance() {
        return INSTANCE;
    }

    @Override
    public Socket createSocket(HttpContext param1) throws IOException {
        return new Socket();
    }

    @Override
    public Socket connectSocket(int param1, Socket param2, HostPort2 param3, InetSocketAddress param4, InetSocketAddress param5, HttpContext param6) throws IOException {
        Socket v7;
        Socket socket = v7 = param2 != null ? param2 : this.createSocket(param6);
        if (param5 != null) {
            v7.bind(param5);
        }
        try {
            v7.connect(param4, param1);
            return v7;
        }
        catch (IOException v8) {
            try {
                v7.close();
                throw v8;
            }
            catch (IOException iOException) {
                throw v8;
            }
        }
    }
}


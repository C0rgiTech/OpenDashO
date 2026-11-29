package com.preemptive.dasho;

import com.preemptive.dasho.HttpInetConnection;
import com.preemptive.dasho.HttpMessageExchange;
import java.io.IOException;
import java.net.Socket;
import javax.net.ssl.SSLSession;

public interface ManagedHttpClientConnection
extends HttpMessageExchange,
HttpInetConnection {
    public void bind(Socket var1) throws IOException;

    public Socket getSocket();

    public SSLSession getSSLSession();
}


package com.preemptive.dasho.support.http;

import java.io.IOException;
import java.net.Socket;
import java.net.UnknownHostException;

public interface SocketConnector
extends SocketConnector2 {
    public Socket connectToHost(Socket var1, String var2, int var3, HttpContext var4) throws IOException, UnknownHostException;
}

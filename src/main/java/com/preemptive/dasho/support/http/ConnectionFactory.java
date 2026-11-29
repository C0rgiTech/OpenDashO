package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.http.server.Connector;
import com.preemptive.dasho.support.http.server.MutableHttpFields;
import com.preemptive.dasho.support.http.server.ResponseContent;
import java.util.List;

public interface ConnectionFactory {
    public String getProtocol();

    public List<String> getAcceptors();

    public ChunkedStream newConnection(Connector var1, NetworkConnection var2);

    public static interface Detecting
    extends ConnectionFactory {
    }

    public static interface Upgrading
    extends ConnectionFactory {
        public ChunkedStream upgradeConnection(Connector var1, NetworkConnection var2, ResponseContent.StreamContent var3, MutableHttpFields var4) throws HttpException;
    }
}

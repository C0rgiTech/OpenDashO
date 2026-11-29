package com.preemptive.dasho;

import com.preemptive.dasho.ChunkedStream;
import com.preemptive.dasho.Connector;
import com.preemptive.dasho.HttpException;
import com.preemptive.dasho.MutableHttpFields;
import com.preemptive.dasho.NetworkConnection;
import com.preemptive.dasho.ResponseContent;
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


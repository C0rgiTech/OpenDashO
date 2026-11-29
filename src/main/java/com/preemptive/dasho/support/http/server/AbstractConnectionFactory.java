package com.preemptive.dasho.support.http.server;

import com.preemptive.dasho.support.io.ChannelHandlerContext;
import com.preemptive.dasho.support.http.ChunkedStream;
import com.preemptive.dasho.support.http.ConnectionFactory;
import com.preemptive.dasho.support.http.NetworkConnection;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.eclipse.jetty.util.annotation.ManagedAttribute;
import org.eclipse.jetty.util.annotation.ManagedObject;
import org.eclipse.jetty.util.component.ContainerLifeCycle;

@ManagedObject
public abstract class AbstractConnectionFactory
extends ContainerLifeCycle
implements ConnectionFactory {
    private final String protocol;
    private final List<String> protocols;
    private int inputBufferSize = 8192;

    public AbstractConnectionFactory(String param1) {
        this.protocol = param1;
        this.protocols = Collections.unmodifiableList(Arrays.asList(param1));
    }

    @Override
    @ManagedAttribute(value="The protocol name", readonly=true)
    public String getProtocol() {
        return this.protocol;
    }

    @Override
    public List<String> getAcceptors() {
        return this.protocols;
    }

    @ManagedAttribute(value="The buffer size used to read from the network")
    public int getInputBufferSize() {
        return this.inputBufferSize;
    }

    public void setInputBufferSize(int param1) {
        this.inputBufferSize = param1;
    }

    public ChannelHandlerContext newConnection(ChannelHandlerContext param1, Connector param2, NetworkConnection param3) {
        Object v4;
        param1.setInvokeMask(this.getInputBufferSize());
        if (param2 instanceof ContainerLifeCycle) {
            v4 = (ContainerLifeCycle)((Object)param2);
            for (ChunkedStream.StreamListener v6 : ((ContainerLifeCycle)v4).getBeans(ChunkedStream.StreamListener.class)) {
                param1.notifyHandlerAdded(v6);
            }
        }
        java.util.Iterator<ChunkedStream.StreamListener> v7 = this.getBeans(ChunkedStream.StreamListener.class).iterator();
        while (v7.hasNext()) {
            ChunkedStream.StreamListener v5 = v7.next();
            param1.notifyHandlerAdded(v5);
        }
        return param1;
    }

    @Override
    public String toString() {
        return String.format("%s@%x%s", this.getClass().getSimpleName(), this.hashCode(), this.getAcceptors());
    }
}

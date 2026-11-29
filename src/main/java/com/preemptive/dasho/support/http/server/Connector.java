package com.preemptive.dasho.support.http.server;

import com.preemptive.dasho.support.io.ByteBufferPool;
import com.preemptive.dasho.support.concurrent.CancellableTask;
import com.preemptive.dasho.support.http.ConnectionFactory;
import java.util.Collection;
import java.util.concurrent.Executor;
import org.eclipse.jetty.util.annotation.ManagedObject;
import org.eclipse.jetty.util.component.Container;
import org.eclipse.jetty.util.component.LifeCycle;

@ManagedObject(value="Connector Interface")
public interface Connector
extends LifeCycle,
Container {
    public JettyHttpServer getServer();

    public Executor getExecutor();

    public ScheduledTaskExecutor getScheduler();

    public ByteBufferPool getDefaultConnectionFactory();

    public ConnectionFactory getConnectionFactoryByName(String var1);

    public Collection<ConnectionFactory> getConnectionFactories();

    public String getProtocol();
}

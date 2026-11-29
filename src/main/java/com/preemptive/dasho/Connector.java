package com.preemptive.dasho;

import com.preemptive.dasho.ByteBufferPool;
import com.preemptive.dasho.CancellableTask;
import com.preemptive.dasho.ConnectionFactory;
import com.preemptive.dasho.JettyHttpServer;
import com.preemptive.dasho.ScheduledTaskExecutor;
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


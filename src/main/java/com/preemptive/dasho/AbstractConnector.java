package com.preemptive.dasho;

import com.preemptive.dasho.ArrayByteBufferPool;
import com.preemptive.dasho.AvailableProcessors;
import com.preemptive.dasho.ByteBufferPool;
import com.preemptive.dasho.CancellableTask;
import com.preemptive.dasho.ConnectionFactory;
import com.preemptive.dasho.Connector;
import com.preemptive.dasho.HttpChannel;
import com.preemptive.dasho.JettyHttpServer;
import com.preemptive.dasho.ListenerMultiplexer;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.NetworkConnection;
import com.preemptive.dasho.ReentrantLockGuard;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.ScheduledExecutorScheduler2;
import com.preemptive.dasho.ScheduledTaskExecutor;
import com.preemptive.dasho.SslConnectionFactory;
import com.preemptive.dasho.StringCache;
import java.io.IOException;
import java.nio.channels.ClosedByInterruptException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.stream.Collectors;
import org.eclipse.jetty.util.annotation.ManagedAttribute;
import org.eclipse.jetty.util.annotation.ManagedObject;
import org.eclipse.jetty.util.component.Container;
import org.eclipse.jetty.util.component.ContainerLifeCycle;
import org.eclipse.jetty.util.component.Dumpable;
import org.eclipse.jetty.util.component.Listener;
import org.eclipse.jetty.util.thread.ThreadPoolBudget;

@ManagedObject(value="Abstract implementation of the Connector Interface")
public abstract class AbstractConnector
extends ContainerLifeCycle
implements Connector,
CancellableTask,
Dumpable {
    public static final Logger LOG = ResourceLoader.getLogger(AbstractConnector.class);
    private final ReentrantLockGuard lock = new ReentrantLockGuard();
    private final Condition lockCondition = this.lock.newCondition();
    private final Map<String, ConnectionFactory> factories = new LinkedHashMap<String, ConnectionFactory>();
    private final JettyHttpServer server;
    private final Executor executor;
    private final ScheduledTaskExecutor scheduler;
    private final ByteBufferPool byteBufferPool;
    private final Thread[] acceptors;
    private final Set<NetworkConnection> connecting = Collections.newSetFromMap(new ConcurrentHashMap());
    private final Set<NetworkConnection> connectingUnmodifiable = Collections.unmodifiableSet(this.connecting);
    private final CancellableTask.LazyCancellableTask connectionStatistics = new CancellableTask.LazyCancellableTask();
    private HttpChannel.Listener connectionFactory = HttpChannel.NULL_LISTENER;
    private CountDownLatch shutdownLatch;
    private long idleTimeout = 30000L;
    private String host;
    private ConnectionFactory defaultProtocol;
    private String protocol;
    private int acceptQueueSize = -2;
    private boolean reuseAddress = true;
    private ThreadPoolBudget.Lease threadPoolBudgetLease;

    public AbstractConnector(JettyHttpServer param1, Executor param2, ScheduledTaskExecutor param3, ByteBufferPool param4, int param5, ConnectionFactory ... param6) {
        this.server = param1;
        Executor executor = this.executor = param2 != null ? param2 : this.server.getThreadPool();
        if (param3 == null) {
            param3 = this.server.getBean(ScheduledTaskExecutor.class);
        }
        ScheduledTaskExecutor scheduledTaskExecutor = this.scheduler = param3 != null ? param3 : new ScheduledExecutorScheduler2(String.format("Connector-Scheduler-%x", this.hashCode()), false);
        if (param4 == null) {
            param4 = this.server.getBean(ByteBufferPool.class);
        }
        this.byteBufferPool = param4 != null ? param4 : new ArrayByteBufferPool();
        this.addBean(this.server, false);
        this.addBean(this.executor);
        if (param2 == null) {
            this.unmanage(this.executor);
        }
        this.addBean(this.scheduler);
        this.addBean(this.byteBufferPool);
        for (ConnectionFactory v10 : param6) {
            this.addProtocol(v10);
        }
        int v7 = AvailableProcessors.getAvailableProcessors();
        if (param5 < 0) {
            param5 = Math.max(1, Math.min(4, v7 / 8));
        }
        if (param5 > v7) {
            LOG.debug2("Acceptors should be <= availableProcessors: " + this, new Object[0]);
        }
        this.acceptors = new Thread[param5];
    }

    public HttpChannel.Listener getConnectionFactory() {
        return this.connectionFactory;
    }

    @Override
    public JettyHttpServer getServer() {
        return this.server;
    }

    @Override
    public Executor getExecutor() {
        return this.executor;
    }

    @Override
    public ByteBufferPool getDefaultConnectionFactory() {
        return this.byteBufferPool;
    }

    @ManagedAttribute(value="The connection idle timeout in milliseconds")
    public long getIdleTimeout() {
        return this.idleTimeout;
    }

    @ManagedAttribute(value="number of acceptor threads")
    public int getAcceptQueueSize() {
        return this.acceptors.length;
    }

    @Override
    public void doStart() throws Exception {
        String v42;
        Object v3;
        this.connectionStatistics.cancel();
        if (this.host == null) {
            throw new IllegalStateException("No default protocol for " + this);
        }
        AbstractConnector abstractConnector = this;
        this.defaultProtocol = abstractConnector.getConnectionFactoryByName(abstractConnector.host);
        if (this.defaultProtocol == null) {
            throw new IllegalStateException("No protocol factory for default protocol '" + this.host + "' in " + this);
        }
        SslConnectionFactory v1 = this.getBean(SslConnectionFactory.class);
        if (v1 != null && (v3 = this.getConnectionFactoryByName(v42 = v1.getNextProtocol())) == null) {
            throw new IllegalStateException("No protocol factory for SSL next protocol: '" + v42 + "' in " + this);
        }
        this.threadPoolBudgetLease = ThreadPoolBudget.check(this.getExecutor(), this, this.acceptors.length);
        super.doStart();
        this.shutdownLatch = new CountDownLatch(this.acceptors.length);
        for (int v43 = 0; v43 < this.acceptors.length; ++v43) {
            Acceptor v44 = new Acceptor(v43);
            this.addBean(v44);
            this.getExecutor().execute(v44);
        }
        LOG.info("Started {}", this);
    }

   public void onShutdown() {
      ReentrantLockGuard.LockHandle v1 = this.lock.acquire();
      try {
         Thread[] v2 = this.acceptors;
         for (int v4 = 0; v4 < v2.length; ++v4) {
            Thread v5 = v2[v4];
            if (v5 != null) {
               v5.interrupt();
            }
         }
      }
      catch (Throwable v6) {
         if (v1 != null) {
            try {
               v1.close();
            }
            catch (Throwable v7) {
               v6.addSuppressed(v7);
            }
         }
         throw v6;
      }
      if (v1 != null) {
         v1.close();
      }
   }

    @Override
    public Future<Void> startTask() {
        return this.connectionStatistics.startTask();
    }

    @Override
    public boolean isRunning() {
        return this.connectionStatistics.isRunning();
    }

    @Override
    public void doStop22() throws Exception {
        if (this.threadPoolBudgetLease != null) {
            this.threadPoolBudgetLease.close();
        }
        this.onShutdown();
        long v1 = this.getStopTimeout();
        CountDownLatch v3 = this.shutdownLatch;
        if (v1 > 0L && v3 != null && this.getAcceptQueueSize() > 0) {
            v3.await(v1, TimeUnit.MILLISECONDS);
        }
        this.shutdownLatch = null;
        super.doStop22();
        Iterator v4 = this.getBeans(Acceptor.class).iterator();
        while (true) {
            if (!v4.hasNext()) {
                LOG.info("Stopped {}", this);
                return;
            }
            Acceptor v5 = (Acceptor)v4.next();
            this.removeBean(v5);
        }
    }

    public abstract void setAcceptQueueSize(int var1) throws IOException, InterruptedException;

    @Override
    public ConnectionFactory getConnectionFactoryByName(String param1) {
        ConnectionFactory v32;
        ReentrantLockGuard.LockHandle v2 = this.lock.acquire();
        try {
            v32 = this.factories.get(StringCache.toLowerCase(param1));
        }
        finally {
            if (v2 != null) {
                v2.close();
            }
        }
        return v32;
    }

    /*
     * Exception decompiling
     */
    @Override
   public <T> T getBean(Class<T> param1) {
        ReentrantLockGuard.LockHandle v2 = this.lock.acquire();
        try {
            for (ConnectionFactory v4 : this.factories.values()) {
                if (param1.isAssignableFrom(v4.getClass())) {
                    return (T)v4;
                }
            }
            return null;
        }
        finally {
            if (v2 != null) {
                v2.close();
            }
        }
    }

   public void addProtocol(ConnectionFactory param1) {
      if (this.isRunning()) {
         throw new IllegalStateException(this.getState());
      } else {
         Set<ConnectionFactory> v2 = new HashSet<ConnectionFactory>();

         for (String v4 : param1.getAcceptors()) {
            String v6 = StringCache.toLowerCase(v4);
            ConnectionFactory v5 = this.factories.remove(v6);
            if (v5 != null) {
               if (v5.getProtocol().equals(this.host)) {
                  this.host = null;
               }

               v2.add(v5);
            }

            this.factories.put(v6, param1);
         }

         for (ConnectionFactory var9 : this.factories.values()) {
            v2.remove(var9);
         }

         for (ConnectionFactory var10 : v2) {
            this.removeBean(var10);
            if (LOG.isDebugEnabled()) {
               LOG.debug("{} removed {}", this, var10);
            }
         }

         this.addBean(param1);
         if (this.host == null) {
            this.host = param1.getProtocol();
         }

         if (LOG.isDebugEnabled()) {
            LOG.debug("{} added {}", this, param1);
         }
      }
   }

    @Override
    public Collection<ConnectionFactory> getConnectionFactories() {
        return this.factories.values();
    }

    public void setIdleTimeout(int param1) {
        int v2 = this.acceptQueueSize;
        this.acceptQueueSize = param1;
        if (v2 != param1 && this.isStarted()) {
            for (Thread v6 : this.acceptors) {
                v6.setPriority(Math.max(1, Math.min(10, v6.getPriority() - v2 + param1)));
            }
        }
    }

    @ManagedAttribute(value="Protocols supported by this connector")
    public List<String> getProtocols() {
        return new ArrayList<String>(this.factories.keySet());
    }

    @ManagedAttribute(value="This connector's default protocol")
    public String getHost() {
        return this.host;
    }

    public ConnectionFactory getDefaultProtocol() {
        if (this.isStarted()) {
            return this.defaultProtocol;
        }
        return this.getConnectionFactoryByName(this.host);
    }

    public boolean handleFatalError(Throwable param1) {
        if (!this.isRunning()) {
            LOG.fatal(param1);
            return false;
        }
        if (param1 instanceof InterruptedException) {
            LOG.debugThrowable(param1);
            return true;
        }
        if (param1 instanceof ClosedByInterruptException) {
            LOG.debugThrowable(param1);
            return false;
        }
        LOG.debug(param1);
        try {
            Thread.sleep(1000L);
            return true;
        }
        catch (Throwable v2) {
            LOG.fatal(v2);
            return false;
        }
    }

    public void addConnection(NetworkConnection param1) {
        this.connecting.add(param1);
    }

    public void removeConnection(NetworkConnection param1) {
        this.connecting.remove(param1);
    }

    @Override
    public ScheduledTaskExecutor getScheduler() {
        return this.scheduler;
    }

    @Override
    public String getProtocol() {
        return this.protocol;
    }

    @Override
    public String toString() {
        return String.format("%s@%x{%s, %s}", this.protocol == null ? this.getClass().getSimpleName() : this.protocol, this.hashCode(), this.getHost(), this.getProtocols().stream().collect(Collectors.joining(", ", "(", ")")));
    }

    public static /* synthetic */ HttpChannel.Listener setConnectionFactory(AbstractConnector param0, HttpChannel.Listener param1) {
        param0.connectionFactory = param1;
        return param1;
    }

    public static /* synthetic */ int getAcceptQueueSizeOf(AbstractConnector param0) {
        return param0.acceptQueueSize;
    }

    public static /* synthetic */ Thread[] getAcceptors(AbstractConnector param0) {
        return param0.acceptors;
    }

    public static /* synthetic */ ReentrantLockGuard getLock(AbstractConnector param0) {
        return param0.lock;
    }

    public static /* synthetic */ boolean isReuseAddressOf(AbstractConnector param0) {
        return param0.reuseAddress;
    }

    public static /* synthetic */ Condition getLockCondition(AbstractConnector param0) {
        return param0.lockCondition;
    }

    public static /* synthetic */ CountDownLatch getShutdownLatch(AbstractConnector param0) {
        return param0.shutdownLatch;
    }

    private class Acceptor
    implements Runnable {
        private final int port;
        private String name;

        private Acceptor(int param2) {
            this.port = param2;
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
         * Unable to fully structure code
         * Enabled aggressive block sorting
         * Enabled unnecessary exception pruning
         * Enabled aggressive exception aggregation
         * Converted monitor instructions to comments
         * Lifted jumps to return sites
         */
        @Override
        public void run() {
            Thread v1 = Thread.currentThread();
            String v2 = v1.getName();
            this.name = String.format("%s-acceptor-%d@%x-%s", new Object[]{v2, this.port, this.hashCode(), AbstractConnector.this.toString()});
            v1.setName(this.name);
            int v3 = v1.getPriority();
            if (AbstractConnector.getAcceptQueueSizeOf(AbstractConnector.this) != 0) {
                v1.setPriority(Math.max(1, Math.min(10, v3 + AbstractConnector.getAcceptQueueSizeOf(AbstractConnector.this))));
            }
            synchronized (AbstractConnector.this) {
                AbstractConnector.getAcceptors(AbstractConnector.this)[this.port] = v1;
            }
            try {
                while (AbstractConnector.this.isRunning()) {
                    try {
                        ReentrantLockGuard.LockHandle v4 = AbstractConnector.getLock(AbstractConnector.this).acquire();
                        try {
                            if (!AbstractConnector.isReuseAddressOf(AbstractConnector.this) && AbstractConnector.this.isRunning()) {
                                AbstractConnector.getLockCondition(AbstractConnector.this).await();
                            }
                        }
                        finally {
                            if (v4 != null) {
                                v4.close();
                            }
                        }
                        AbstractConnector.this.setAcceptQueueSize(this.port);
                    }
                    catch (InterruptedException v4) {
                        continue;
                    }
                    catch (Throwable v4) {
                        if (AbstractConnector.this.handleFatalError(v4)) {
                            continue;
                        }
                        break;
                    }
                }
            }
            finally {
                v1.setName(v2);
                if (AbstractConnector.getAcceptQueueSizeOf(AbstractConnector.this) != 0) {
                    v1.setPriority(v3);
                }
            }
            synchronized (AbstractConnector.this) {
                AbstractConnector.getAcceptors(AbstractConnector.this)[this.port] = null;
            }
            CountDownLatch v4 = AbstractConnector.getShutdownLatch(AbstractConnector.this);
            if (v4 != null) {
                v4.countDown();
            }
        }
    }
}


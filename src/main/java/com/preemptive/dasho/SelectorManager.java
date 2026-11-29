package com.preemptive.dasho;

import com.preemptive.dasho.AvailableProcessors;
import com.preemptive.dasho.ChunkedStream;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.NetworkConnection;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.ScheduledTaskExecutor;
import java.io.Closeable;
import java.io.IOException;
import java.nio.channels.SelectableChannel;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EventListener;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntUnaryOperator;
import org.eclipse.jetty.io.AcceptingSelector;
import org.eclipse.jetty.io.ConnectionProduct;
import org.eclipse.jetty.io.ManagedSelector;
import org.eclipse.jetty.server.Session$LifeCycleListener;
import org.eclipse.jetty.util.annotation.ManagedAttribute;
import org.eclipse.jetty.util.annotation.ManagedObject;
import org.eclipse.jetty.util.component.ContainerLifeCycle;
import org.eclipse.jetty.util.component.Dumpable;
import org.eclipse.jetty.util.thread.ThreadPool;
import org.eclipse.jetty.util.thread.ThreadPoolBudget;

@ManagedObject(value="Manager of the NIO Selectors")
public abstract class SelectorManager
extends ContainerLifeCycle
implements Dumpable {
    public static final Logger LOG = ResourceLoader.getLogger(SelectorManager.class);
    private final Executor executor;
    private final ScheduledTaskExecutor scheduler;
    private final ManagedSelector[] selectors;
    private final AtomicInteger selectorIndex = new AtomicInteger();
    private final IntUnaryOperator connectionCount;
    private final List<Session$LifeCycleListener> eventListeners = new ArrayList<Session$LifeCycleListener>();
    private long connectTimeout = 15000L;
    private ThreadPoolBudget.Lease threadPoolBudgetLease;

    private static int newSelector(Executor param0) {
        if (param0 instanceof ThreadPool.SizedThreadPool) {
            int v1 = ((ThreadPool.SizedThreadPool)param0).getMaxThreads();
            int v2 = AvailableProcessors.getAvailableProcessors();
            return Math.max(1, Math.min(v2 / 2, v1 / 16));
        }
        return Math.max(1, AvailableProcessors.getAvailableProcessors() / 2);
    }

    public SelectorManager(Executor param12, ScheduledTaskExecutor param2, int param3) {
        if (param3 <= 0) {
            param3 = SelectorManager.newSelector(param12);
        }
        this.executor = param12;
        this.scheduler = param2;
        this.selectors = new ManagedSelector[param3];
        this.connectionCount = param1 -> (param1 + 1) % this.selectors.length;
    }

    @ManagedAttribute(value="The Executor")
    public Executor getExecutor() {
        return this.executor;
    }

    public void execute(Runnable param1) {
        this.executor.execute(param1);
    }

    private final ManagedSelector getSelector() {
        return this.selectors[this.selectorIndex.updateAndGet(this.connectionCount)];
    }

    public void accept(SelectableChannel param1) {
        this.connect(param1, null);
    }

    public void connect(SelectableChannel param1, Object param2) {
        ManagedSelector v3 = this.getSelector();
        Objects.requireNonNull(v3);
        v3.submit(new ConnectionProduct(v3, param1, param2));
    }

    public Closeable register(SelectableChannel param1) {
        ManagedSelector v2 = this.getSelector();
        Objects.requireNonNull(v2);
        AcceptingSelector v3 = new AcceptingSelector(v2, param1);
        v2.submit(v3);
        return v3;
    }

    public void unregister(SelectableChannel param1) throws IOException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void doStart() throws Exception {
        this.threadPoolBudgetLease = ThreadPoolBudget.check(this.getExecutor(), this, this.selectors.length);
        for (int v1 = 0; v1 < this.selectors.length; ++v1) {
            ManagedSelector v2;
            this.selectors[v1] = v2 = this.selector(v1);
            this.addBean(v2);
        }
        super.doStart();
    }

    public ManagedSelector selector(int param1) {
        return new ManagedSelector(this, param1);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Unable to fully structure code
     */
    @Override
   public void doStop22() throws Exception {
      try {
         super.doStop22();
      } finally {
         for (ManagedSelector v9 : this.selectors) {
            if (v9 != null) {
               this.removeBean(v9);
            }
         }

         Arrays.fill(this.selectors, null);
         if (this.threadPoolBudgetLease != null) {
            this.threadPoolBudgetLease.close();
         }
      }
   }

    public void acceptedConnection(NetworkConnection param1) {
    }

    public void rejectedConnection(NetworkConnection param1) {
    }

    public void addConnection(ChunkedStream param1) {
        try {
            param1.fillInterested();
            return;
        }
        catch (Throwable v2) {
            if (this.isRunning()) {
                LOG.warnWithError("Exception while notifying connection " + param1, v2);
                throw v2;
            }
            LOG.debugThrowableMessage("Exception while notifying connection " + param1, v2);
            throw v2;
        }
    }

    public void removeConnection(ChunkedStream param1) {
        try {
            param1.invokeChannelInactive();
            return;
        }
        catch (Throwable v2) {
            LOG.debugThrowableMessage("Exception while notifying connection " + param1, v2);
        }
    }

    public boolean isRegistered(SelectableChannel param1) throws IOException {
        return ((SocketChannel)param1).finishConnect();
    }

    public boolean contains(SelectableChannel param1) {
        return ((SocketChannel)param1).isConnectionPending();
    }

    public SelectableChannel doRegister(SelectableChannel param1) throws IOException {
        return ((ServerSocketChannel)param1).accept();
    }

    public void connectionFailed(SelectableChannel param1, Throwable param2, Object param3) {
        LOG.warnWithError(String.format("%s - %s", param1, param3), param2);
    }

    public Selector openSelector() throws IOException {
        return Selector.open();
    }

    public abstract NetworkConnection createConnection(SelectableChannel var1, ManagedSelector var2, SelectionKey var3) throws IOException;

    public abstract ChunkedStream newConnection(SelectableChannel var1, NetworkConnection var2, Object var3) throws IOException;

    public void addEventListener(EventListener param1) {
        if (this.isRunning()) {
            throw new IllegalStateException(this.toString());
        }
        if (!(param1 instanceof Session$LifeCycleListener)) return;
        this.addSessionListener((Session$LifeCycleListener)param1);
    }

    public void removeEventListener(EventListener param1) {
        if (this.isRunning()) {
            throw new IllegalStateException(this.toString());
        }
        if (param1 instanceof Session$LifeCycleListener) {
            this.removeSessionListener((Session$LifeCycleListener)param1);
        }
    }

    public void addSessionListener(Session$LifeCycleListener param1) {
        if (!this.eventListeners.contains(param1)) {
            this.eventListeners.add(param1);
        }
    }

    public void removeSessionListener(Session$LifeCycleListener param1) {
        this.eventListeners.remove(param1);
    }

    public void onConnectionClosed(SelectableChannel param1) {
        Iterator<Session$LifeCycleListener> v2 = this.eventListeners.iterator();
        while (v2.hasNext()) {
            Session$LifeCycleListener v3 = v2.next();
            try {
                v3.onSessionCreated(param1);
                continue;
            }
            catch (Throwable v4) {
                LOG.debug(v4);
                continue;
            }
        }
        return;
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void onConnectionFailed(SelectableChannel param1, Throwable param2) {
        Iterator<Session$LifeCycleListener> v3 = this.eventListeners.iterator();
        while (v3.hasNext()) {
            Session$LifeCycleListener v4 = v3.next();
            {
                v4.onSessionIdChanged(param1, param2);
                continue;
            }
        }
        return;
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void onConnectionOpened(SelectableChannel param1) {
        Iterator<Session$LifeCycleListener> v2 = this.eventListeners.iterator();
        while (v2.hasNext()) {
            Session$LifeCycleListener v3 = v2.next();
            {
                v3.onSessionDestroyed(param1);
                continue;
            }
        }
        return;
    }
}


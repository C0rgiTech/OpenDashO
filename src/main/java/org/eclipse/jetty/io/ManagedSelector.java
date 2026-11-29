package org.eclipse.jetty.io;

import com.preemptive.dasho.ChunkedStream;
import com.preemptive.dasho.DumpRecord;
import com.preemptive.dasho.DurationStatistics;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.NetworkConnection;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.ScheduledExecutorScheduler;
import com.preemptive.dasho.SelectorManager;
import com.preemptive.dasho.ShutdownRegistry;
import com.preemptive.dasho.StreamRedirector;
import java.io.Closeable;
import java.io.IOException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.nio.channels.ClosedSelectorException;
import java.nio.channels.SelectableChannel;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import org.eclipse.jetty.io.CloseSelectorUpdate;
import org.eclipse.jetty.io.ConnectUpdate;
import org.eclipse.jetty.io.CreateEndPoint;
import org.eclipse.jetty.io.DestroyEndPoint;
import org.eclipse.jetty.io.DestroySelectorUpdate;
import org.eclipse.jetty.io.DumpKeysUpdate;
import org.eclipse.jetty.io.Selectable;
import org.eclipse.jetty.io.SelectingUpdate;
import org.eclipse.jetty.io.SelectorRunner;
import org.eclipse.jetty.io.SelectorUpdate;
import org.eclipse.jetty.util.component.ContainerLifeCycle;
import org.eclipse.jetty.util.component.Dumpable;
import com.preemptive.dasho.ConnectionPoolProxy;

public class ManagedSelector
extends ContainerLifeCycle
implements Dumpable {
    private static final Logger LOG = ResourceLoader.getLogger(ManagedSelector.class);
    private static final boolean FORCE_SELECT_NOW;
    private final AtomicBoolean started = new AtomicBoolean(false);
    private boolean selecting;
    private final SelectorManager selectorManager;
    private final int selectorId;
    private final ShutdownRegistry strategy;
    private Selector selector;
    private Deque<SelectorUpdate> updates = new ArrayDeque<SelectorUpdate>();
    private Deque<SelectorUpdate> updateable = new ArrayDeque<SelectorUpdate>();
    private final DurationStatistics updatesStats = new DurationStatistics();

    public ManagedSelector(SelectorManager param1, int param2) {
        this.selectorManager = param1;
        this.selectorId = param2;
        SelectorRunner v3 = new SelectorRunner(this);
        Executor v4 = param1.getExecutor();
        this.strategy = new ScheduledExecutorScheduler(v3, v4);
        this.addBean(this.strategy, true);
        this.setStopTimeout(5000L);
    }

    @Override
    public void doStart() throws Exception {
        super.doStart();
        this.selector = this.selectorManager.openSelector();
        this.selectorManager.execute(this.strategy::runShutdownHooks);
        SelectingUpdate v1 = new SelectingUpdate(this);
        this.submit(v1);
        SelectingUpdate.access$000(v1).await();
    }

    @Override
    public void doStop22() throws Exception {
        if (this.started.compareAndSet(true, false) && this.selector != null) {
            DestroySelectorUpdate v1 = new DestroySelectorUpdate(this);
            this.submit(v1);
            DestroySelectorUpdate.access$000(v1).await();
            CloseSelectorUpdate v2 = new CloseSelectorUpdate(this);
            this.submit(v2);
            CloseSelectorUpdate.access$000(v2).await();
        }
        super.doStop22();
    }

    public int select(Selector param1, boolean param2) throws IOException {
        int n;
        if (param2) {
            n = param1.selectNow();
            return n;
        }
        n = param1.select();
        return n;
    }

    public int doSelect(Selector param1) throws IOException {
        try {
            int v2 = this.select(param1, false);
            if (v2 == 0) {
                if (LOG.isDebugEnabled()) {
                    LOG.debug("Selector {} woken with none selected", param1);
                }
                if (Thread.interrupted() && !this.isRunning()) {
                    throw new ClosedSelectorException();
                }
                if (FORCE_SELECT_NOW) {
                    v2 = this.select(param1, true);
                }
            }
            return v2;
        }
        catch (ClosedSelectorException v2) {
            throw v2;
        }
        catch (Throwable v2) {
            this.onSelectFailure(param1, v2);
            return 0;
        }
    }

    /*
     * Exception decompiling
     */
   public void onSelectFailure(Selector param1, Throwable param2) throws IOException {
      LOG.info("Caught select() failure, trying to recover: {}", param2.toString());
      if (LOG.isDebugEnabled()) {
         LOG.debugThrowable(param2);
      }

      Selector v3 = this.selectorManager.openSelector();

      for (SelectionKey v5 : param1.keys()) {
         var v6 = v5.channel();
         int v7 = getInterestOps(v5);
         if (v7 >= 0) {
            try {
               var v8 = v5.attachment();
               var v9 = v6.register(v3, v7, v8);
               if (v8 instanceof Selectable) {
                  ((Selectable)v8).setSelectionKey(v9);
               }

               v5.cancel();
               if (LOG.isDebugEnabled()) {
                  LOG.debug("Transferred {} iOps={} att={}", v6, v7, v8);
               }
            } catch (Throwable var10) {
               if (LOG.isDebugEnabled()) {
                  LOG.debug("Could not transfer {}", v6, var10);
               }

               StreamRedirector.closeQuietly(v6);
            }
         } else {
            if (LOG.isDebugEnabled()) {
               LOG.debug("Invalid interestOps for {}", v6);
            }

            StreamRedirector.closeQuietly(v6);
         }
      }

      StreamRedirector.closeQuietly(param1);
      this.selector = v3;
   }

    public void onFatalSelectFailure(Throwable param1) {
    }

    public void submit(SelectorUpdate param1) {
        this.queueUpdate(param1, false);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private final void queueUpdate(SelectorUpdate param1, boolean param2) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("Queued change lazy={} {} on {}", param2, param1, this);
        }
        Selector v3 = null;
        synchronized (this) {
            this.updates.offer(param1);
            if (this.selecting && !param2) {
                v3 = this.selector;
                this.selecting = false;
            }
        }
        if (v3 == null) return;
        if (LOG.isDebugEnabled()) {
            LOG.debug("Wakeup on submit {}", this);
        }
        v3.wakeup();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private final void wakeup() {
        if (LOG.isDebugEnabled()) {
            LOG.debug("Wakeup {}", this);
        }
        Selector v1 = null;
        synchronized (this) {
            if (this.selecting) {
                v1 = this.selector;
                this.selecting = false;
            }
        }
        if (v1 == null) return;
        v1.wakeup();
    }

    private final void execute(Runnable param1) {
        try {
            this.selectorManager.execute(param1);
            return;
        }
        catch (RejectedExecutionException rejectedExecutionException) {
            if (!(param1 instanceof Closeable)) return;
            StreamRedirector.closeQuietly((Closeable)((Object)param1));
            return;
        }
    }

    private final void processConnect(SelectionKey param1, ConnectUpdate param2) {
        SelectableChannel v3 = param1.channel();
        try {
            param1.attach(ConnectUpdate.access$000(param2));
            boolean v4 = this.selectorManager.isRegistered(v3);
            if (LOG.isDebugEnabled()) {
                LOG.debug("Connected {} {}", v4, v3);
            }
            if (!v4) throw new ConnectException();
            if (!ConnectUpdate.lambda$update$0(param2).cancel()) throw new SocketTimeoutException("Concurrent Connect Timeout");
            param1.interestOps(0);
            this.execute(new CreateEndPoint(this, param2, param1));
            return;
        }
        catch (Throwable v4) {
            param2.connectionFailed(v4);
            return;
        }
    }

    public void connectionOpened(NetworkConnection param1) {
        this.selectorManager.acceptedConnection(param1);
    }

    public void connectionClosed(NetworkConnection param1) {
        this.selectorManager.rejectedConnection(param1);
    }

    private final void createEndPoint(SelectableChannel param1, SelectionKey param2) throws IOException {
        NetworkConnection v3 = this.selectorManager.createConnection(param1, this, param2);
        ChunkedStream v4 = this.selectorManager.newConnection(param1, v3, param2.attachment());
        v3.setConnection(v4);
        this.queueUpdate(param3 -> {
            SelectionKey v5 = param1.keyFor(param3);
            if (v5 != null && v3 instanceof Selectable) {
                ((Selectable)((Object)v3)).setSelectionKey(v5);
                v5.attach(v3);
            }
        }, true);
        v3.shutdownOutput22();
        this.connectionOpened(v3);
        this.selectorManager.addConnection(v4);
        if (LOG.isDebugEnabled()) {
            LOG.debug("Created {}", v3);
        }
    }

    public final void destroyEndPoint(NetworkConnection param1) {
        this.wakeup();
        this.execute(new DestroyEndPoint(this, param1));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     * Converted monitor instructions to comments
     * Lifted jumps to return sites
     */
    private final int getUpdateCount() {
        // MONITORENTER : this
        // MONITOREXIT : this
        return this.updates.size();
    }

    public static int getReadyOps(SelectionKey param0) {
        int n;
        try {
            n = param0.readyOps();
        }
        catch (Throwable v1) {
            LOG.fatal(v1);
            return -1;
        }
        return n;
    }

    public static int getInterestOps(SelectionKey param0) {
        int n;
        try {
            n = param0.interestOps();
        }
        catch (Throwable v1) {
            LOG.fatal(v1);
            return -1;
        }
        return n;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void dump(Appendable param1, String param2) throws IOException {
        ArrayList<SelectorUpdate> v7;
        String v5;
        DumpKeysUpdate v4;
        Selector v3 = this.selector;
        if (v3 != null && v3.isOpen()) {
            v4 = new DumpKeysUpdate();
            v5 = DateTimeFormatter.ISO_OFFSET_DATE_TIME.format(ZonedDateTime.now());
            synchronized (this) {
                v7 = new ArrayList<SelectorUpdate>(this.updates);
                this.updates.addFirst(v4);
                this.selecting = false;
            }
        } else {
            this.dumpObjects(param1, param2, new Object[0]);
            return;
        }
        if (LOG.isDebugEnabled()) {
            LOG.debug("wakeup on dump {}", this);
        }
        v3.wakeup();
        List<String> v9 = v4.awaitKeys(5L, TimeUnit.SECONDS);
        String v6 = DateTimeFormatter.ISO_OFFSET_DATE_TIME.format(ZonedDateTime.now());
        if (v9 == null) {
            v9 = Collections.singletonList("No dump keys retrieved");
        }
        this.dumpObjects(param1, param2, new Object[]{new DumpRecord("updates @ " + v5, v7), new DumpRecord("keys @ " + v6, v9)});
    }

    @Override
    public String toString() {
        Selector v1 = this.selector;
        return String.format("%s id=%s keys=%d selected=%d updates=%d", super.toString(), this.selectorId, v1 != null && v1.isOpen() ? v1.keys().size() : -1, v1 != null && v1.isOpen() ? v1.selectedKeys().size() : -1, this.getUpdateCount());
    }

    public static /* synthetic */ Deque getUpdates(ManagedSelector param0) {
        return param0.updates;
    }

    public static /* synthetic */ Deque setUpdates(ManagedSelector param0, Deque param1) {
        param0.updates = param1;
        return param1;
    }

    public static /* synthetic */ Deque getUpdateable(ManagedSelector param0) {
        return param0.updateable;
    }

    public static /* synthetic */ Deque setUpdateable(ManagedSelector param0, Deque param1) {
        param0.updateable = param1;
        return param1;
    }

    public static /* synthetic */ Logger getLogger() {
        return LOG;
    }

    public static /* synthetic */ Selector getSelector(ManagedSelector param0) {
        return param0.selector;
    }

    public static /* synthetic */ boolean setSelecting(ManagedSelector param0, boolean param1) {
        param0.selecting = param1;
        return param1;
    }

    public static /* synthetic */ boolean isSelecting(ManagedSelector param0) {
        return param0.selecting;
    }

    public static /* synthetic */ DurationStatistics getUpdatesStats(ManagedSelector param0) {
        return param0.updatesStats;
    }

    public static /* synthetic */ Selector setSelector(ManagedSelector param0, Selector param1) {
        param0.selector = param1;
        return param1;
    }

    public static /* synthetic */ void access$processConnect(ManagedSelector param0, SelectionKey param1, ConnectUpdate param2) {
        param0.processConnect(param1, param2);
    }

    public static /* synthetic */ AtomicBoolean getStarted(ManagedSelector param0) {
        return param0.started;
    }

    public static /* synthetic */ SelectorManager getSelectorManager(ManagedSelector param0) {
        return param0.selectorManager;
    }

    public static /* synthetic */ void access$execute(ManagedSelector param0, Runnable param1) {
        param0.execute(param1);
    }

    public static /* synthetic */ void access$createEndPoint(ManagedSelector param0, SelectableChannel param1, SelectionKey param2) throws IOException {
        param0.createEndPoint(param1, param2);
    }

    static {
        String v0 = System.getProperty("org.eclipse.jetty.io.forceSelectNow");
        if (v0 != null) {
            FORCE_SELECT_NOW = Boolean.parseBoolean(v0);
        } else {
            v0 = System.getProperty("os.name");
            FORCE_SELECT_NOW = v0 != null && v0.toLowerCase(Locale.ENGLISH).contains("windows");
        }
    }
}


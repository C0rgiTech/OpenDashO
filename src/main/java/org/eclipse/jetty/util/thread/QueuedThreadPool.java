package org.eclipse.jetty.util.thread;

import com.preemptive.dasho.BlockingQueueAdapter;
import com.preemptive.dasho.DumpRecord;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.PackedIntCounter;
import com.preemptive.dasho.PrivilegedThreadStarter;
import com.preemptive.dasho.ReservedThreadExecutor;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.StringCache;
import java.io.Closeable;
import java.io.IOException;
import java.lang.invoke.LambdaMetafactory;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import org.eclipse.jetty.util.annotation.ManagedAttribute;
import org.eclipse.jetty.util.annotation.ManagedObject;
import org.eclipse.jetty.util.annotation.Name;
import org.eclipse.jetty.util.component.ContainerLifeCycle;
import org.eclipse.jetty.util.component.Dumpable;
import org.eclipse.jetty.util.thread.ThreadPool;
import org.eclipse.jetty.util.thread.ThreadPoolBudget;
import org.eclipse.jetty.util.thread.ThreadPoolRunner;
import org.eclipse.jetty.util.thread.TryExecutor;

@ManagedObject(value="A thread pool")
public class QueuedThreadPool
extends ContainerLifeCycle
implements ThreadFactory,
ThreadPool.SizedThreadPool,
Dumpable,
TryExecutor {
    private static final Logger LOG = ResourceLoader.getLogger(QueuedThreadPool.class);
    private static final Runnable NOOP_RUNNABLE = () -> {};
    private final PackedIntCounter counters = new PackedIntCounter(Integer.MIN_VALUE, 0);
    private final AtomicLong lastShrinkTime = new AtomicLong();
    private final Set<Thread> threads = ConcurrentHashMap.newKeySet();
    private final Object joinLock = new Object();
    private final BlockingQueue<Runnable> queue;
    private final ThreadGroup threadGroup;
    private final ThreadFactory threadFactory;
    private String name = "qtp" + this.hashCode();
    private int idleTimeout;
    private int maxThreads;
    private int minThreads;
    private int reservedThreads = -1;
    private TryExecutor tryExecutor = TryExecutor.NO_TRY;
    private int threadsPriority = 5;
    private boolean daemon = false;
    private boolean detailedDump = false;
    private int maxShrinkCount = 1;
    private ThreadPoolBudget threadPoolBudget;
    private final Runnable runner = new ThreadPoolRunner(this);

    public QueuedThreadPool() {
        this(200);
    }

    public QueuedThreadPool(@Name(value="maxThreads") int param1) {
        this(param1, Math.min(8, param1));
    }

    public QueuedThreadPool(@Name(value="maxThreads") int param1, @Name(value="minThreads") int param2) {
        this(param1, param2, 60000);
    }

    public QueuedThreadPool(@Name(value="maxThreads") int param1, @Name(value="minThreads") int param2, @Name(value="idleTimeout") int param3) {
        this(param1, param2, param3, null);
    }

    public QueuedThreadPool(@Name(value="maxThreads") int param1, @Name(value="minThreads") int param2, @Name(value="idleTimeout") int param3, @Name(value="queue") BlockingQueue<Runnable> param4) {
        this(param1, param2, param3, param4, null);
    }

    public QueuedThreadPool(@Name(value="maxThreads") int param1, @Name(value="minThreads") int param2, @Name(value="idleTimeout") int param3, @Name(value="queue") BlockingQueue<Runnable> param4, @Name(value="threadGroup") ThreadGroup param5) {
        this(param1, param2, param3, -1, param4, param5);
    }

    public QueuedThreadPool(@Name(value="maxThreads") int param1, @Name(value="minThreads") int param2, @Name(value="idleTimeout") int param3, @Name(value="reservedThreads") int param4, @Name(value="queue") BlockingQueue<Runnable> param5, @Name(value="threadGroup") ThreadGroup param6) {
        this(param1, param2, param3, param4, param5, param6, null);
    }

    public QueuedThreadPool(@Name(value="maxThreads") int param1, @Name(value="minThreads") int param2, @Name(value="idleTimeout") int param3, @Name(value="reservedThreads") int param4, @Name(value="queue") BlockingQueue<Runnable> param5, @Name(value="threadGroup") ThreadGroup param6, @Name(value="threadFactory") ThreadFactory param7) {
        if (param1 < param2) {
            throw new IllegalArgumentException("max threads (" + param1 + ") less than min threads (" + param2 + ")");
        }
        this.setMinThreads(param2);
        this.setMaxThreads(param1);
        this.setIdleTimeout(param3);
        this.setStopTimeout(5000L);
        this.setReservedThreads(param4);
        if (param5 == null) {
            int v8 = Math.max(this.minThreads, 8) << 10;
            param5 = new BlockingQueueAdapter<Runnable>(v8, v8);
        }
        this.queue = param5;
        this.threadGroup = param6;
        this.setThreadPoolBudget(new ThreadPoolBudget(this));
        this.threadFactory = param7 == null ? this : param7;
    }

    @Override
    public ThreadPoolBudget getThreadPoolBudget() {
        return this.threadPoolBudget;
    }

    public void setThreadPoolBudget(ThreadPoolBudget param1) {
        if (param1 != null && param1.getThreadPool() != this) {
            throw new IllegalArgumentException();
        }
        this.updateBean(this.threadPoolBudget, param1);
        this.threadPoolBudget = param1;
    }

    @Override
    public void doStart() throws Exception {
        if (this.reservedThreads == 0) {
            this.tryExecutor = TryExecutor.NO_TRY;
        } else {
            ReservedThreadExecutor v1 = new ReservedThreadExecutor(this, this.reservedThreads);
            v1.setIdleTimeout(this.idleTimeout, TimeUnit.MILLISECONDS);
            this.tryExecutor = v1;
        }
        this.addBean(this.tryExecutor);
        this.lastShrinkTime.set(System.nanoTime());
        super.doStart();
        this.counters.setValue(0, 0);
        this.startThreads();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void doStop22() throws Exception {
        if (QueuedThreadPool.LOG.isDebugEnabled()) {
            QueuedThreadPool.LOG.debug("Stopping {}", new Object[]{this});
        }
        super.doStop22();
        this.removeBean(this.tryExecutor);
        this.tryExecutor = TryExecutor.NO_TRY;
        int v1 = this.counters.getAndSetHigh(-2147483648);
        long v2 = this.getStopTimeout();
        BlockingQueue<Runnable> v4 = this.getQueue();
        for (int v5 = 0; v5 < v1; ++v5) {
            v4.offer(QueuedThreadPool.NOOP_RUNNABLE);
        }
        if (v2 > 0L) {
            this.joinThreadsUntil(System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(v2) / 2L);
        }
        Thread.yield();
        Iterator<Thread> v6 = this.threads.iterator();
        while (v6.hasNext()) {
            Thread v7 = v6.next();
            if (QueuedThreadPool.LOG.isDebugEnabled()) {
                QueuedThreadPool.LOG.debug("Interrupting {}", new Object[]{v7});
            }
            v7.interrupt();
        }
        if (v2 > 0L) {
            this.joinThreadsUntil(System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(v2) / 2L);
            Thread.yield();
            if (QueuedThreadPool.LOG.isDebugEnabled()) {
                Iterator<Thread> v8 = this.threads.iterator();
                while (v8.hasNext()) {
                    Thread v9 = v8.next();
                    StringBuilder v10 = new StringBuilder();
                    for (StackTraceElement v11 : v9.getStackTrace()) {
                        v10.append(System.lineSeparator()).append("\tat ").append(v11);
                    }
                    QueuedThreadPool.LOG.debug2("Couldn't stop {}{}", new Object[]{v9, v10.toString()});
                }
            } else {
                Iterator<Thread> v12 = this.threads.iterator();
                while (v12.hasNext()) {
                    Thread v13 = v12.next();
                    QueuedThreadPool.LOG.debug2("{} Couldn't stop {}", new Object[]{this, v13});
                }
            }
        }
        while (!this.queue.isEmpty()) {
            Runnable v14 = this.queue.poll();
            if (v14 instanceof Closeable) {
                try {
                    ((Closeable)v14).close();
                }
                catch (Throwable v15) {
                    QueuedThreadPool.LOG.debug(v15);
                }
                continue;
            }
            if (v14 == QueuedThreadPool.NOOP_RUNNABLE) continue;
            QueuedThreadPool.LOG.debug2("Stopped without executing or closing {}", new Object[]{v14});
        }
        if (this.threadPoolBudget != null) {
            this.threadPoolBudget.reset();
        }
        var v16 = this.joinLock;
        synchronized (v16) {
            v16.notifyAll();
        }
    }

    private final void joinThreadsUntil(long param1) throws InterruptedException {
        Iterator<Thread> v3 = this.threads.iterator();
        boolean bl = true;
        while (true) {
            Thread v4 = null;
            long v5 = 0L;
            if (!bl || (bl = false) || !true) {
                if (v5 > 0L) {
                    v4.join(v5);
                }
            }
            if (!v3.hasNext()) {
                return;
            }
            v4 = v3.next();
            v5 = TimeUnit.NANOSECONDS.toMillis(param1 - System.nanoTime());
            if (!LOG.isDebugEnabled()) continue;
            LOG.debug("Waiting for {} for {}", v4, v5);
        }
    }

    @ManagedAttribute(value="maximum time a thread may be idle in ms")
    public int getIdleTimeout() {
        return this.idleTimeout;
    }

    public void setIdleTimeout(int param1) {
        this.idleTimeout = param1;
        ReservedThreadExecutor v2 = (ReservedThreadExecutor)this.getBean(ReservedThreadExecutor.class);
        if (v2 != null) {
            v2.setIdleTimeout(param1, TimeUnit.MILLISECONDS);
        }
    }

    @Override
    @ManagedAttribute(value="maximum number of threads in the pool")
    public int getMaxThreads() {
        return this.maxThreads;
    }

    public void setMaxThreads(int param1) {
        if (this.threadPoolBudget != null) {
            this.threadPoolBudget.check(param1);
        }
        this.maxThreads = param1;
        if (this.minThreads > this.maxThreads) {
            this.minThreads = this.maxThreads;
        }
    }

    @ManagedAttribute(value="minimum number of threads in the pool")
    public int getMinThreads() {
        return this.minThreads;
    }

    public void setMinThreads(int param1) {
        this.minThreads = param1;
        if (this.minThreads > this.maxThreads) {
            this.maxThreads = this.minThreads;
        }
        if (!this.isStarted()) {
            return;
        }
        this.startThreads();
    }

    @ManagedAttribute(value="number of configured reserved threads or -1 for heuristic")
    public int getReservedThreads() {
        return this.reservedThreads;
    }

    public void setReservedThreads(int param1) {
        if (this.isRunning()) {
            throw new IllegalStateException(this.getState());
        }
        this.reservedThreads = param1;
    }

    @ManagedAttribute(value="priority of threads in the pool")
    public int getThreadsPriority() {
        return this.threadsPriority;
    }

    @ManagedAttribute(value="thread pool uses daemon threads")
    public boolean isDaemon() {
        return this.daemon;
    }

    @ManagedAttribute(value="reports additional details in the dump")
    public boolean isDetailedDump() {
        return this.detailedDump;
    }

    @ManagedAttribute(value="size of the job queue")
    public int getQueueSize() {
        int v1 = this.counters.getLow();
        return Math.max(0, -v1);
    }

    @ManagedAttribute(value="number of threads in the pool")
    public int getThreads() {
        int v1 = this.counters.getHigh();
        return Math.max(0, v1);
    }

    @Override
    public void execute(Runnable param1) {
        int v5;
        int v6;
        int v4;
        long v2;
        do {
            if ((v4 = PackedIntCounter.highOf(v2 = this.counters.get())) != Integer.MIN_VALUE) continue;
            throw new RejectedExecutionException(param1.toString());
        } while (!this.counters.compareAndSetValue(v2, v4 + (v6 = (v5 = PackedIntCounter.lowOf(v2)) <= 0 && v4 < this.maxThreads ? 1 : 0), v5 + v6 - 1));
        if (!this.queue.offer(param1)) {
            if (!this.updateCounts(-v6, 1 - v6)) throw new RejectedExecutionException(param1.toString());
            LOG.debug2("{} rejected {}", this, param1);
            throw new RejectedExecutionException(param1.toString());
        }
        if (LOG.isDebugEnabled()) {
            LOG.debug("queue {} startThread={}", param1, v6);
        }
        while (true) {
            int n = v6;
            v6 += -1;
            if (n <= 0) return;
            this.startThread();
        }
    }

    @Override
    public boolean tryExecute(Runnable param1) {
        TryExecutor v2 = this.tryExecutor;
        if (v2 == null) return false;
        if (!v2.tryExecute(param1)) return false;
        return true;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void join() throws InterruptedException {
        var v1 = this.joinLock;
        synchronized (v1) {
            while (this.isRunning()) {
                this.joinLock.wait();
            }
            while (this.isStopping()) {
                Thread.sleep(1L);
            }
            return;
        }
    }

    private final void startThreads() {
        while (true) {
            int v4;
            long v1;
            int v3;
            block4: {
                block3: {
                    if ((v3 = PackedIntCounter.highOf(v1 = this.counters.get())) == Integer.MIN_VALUE) break block3;
                    v4 = PackedIntCounter.lowOf(v1);
                    if (v3 < this.minThreads || v4 < 0 && v3 < this.maxThreads) break block4;
                }
                return;
            }
            if (!this.counters.compareAndSetValue(v1, v3 + 1, v4 + 1)) continue;
            this.startThread();
        }
    }

    public void startThread() {
        boolean v1 = false;
        try {
            Thread v2 = this.threadFactory.newThread(this.runner);
            if (LOG.isDebugEnabled()) {
                LOG.debug("Starting {}", v2);
            }
            this.threads.add(v2);
            this.lastShrinkTime.set(System.nanoTime());
            v2.start();
            return;
        }
        catch (Throwable v3) {
            if (!v1) {
                this.updateCounts(-1, -1);
            }
            throw v3;
        }
    }

    private final boolean updateCounts(int param1, int param2) {
        int v6;
        int v5;
        long v7;
        long v3;
        do {
            v3 = this.counters.get();
            v5 = PackedIntCounter.highOf(v3);
            v6 = PackedIntCounter.lowOf(v3);
            if (v5 != Integer.MIN_VALUE) continue;
            return false;
        } while (!this.counters.compareAndSet(v3, v7 = PackedIntCounter.pack(v5 + param1, v6 + param2)));
        return true;
    }

    @Override
    public Thread newThread(Runnable param1) {
        return PrivilegedThreadStarter.startThread(() -> {
            Thread v2 = new Thread(this.threadGroup, param1);
            v2.setDaemon(this.isDaemon());
            v2.setPriority(this.getThreadsPriority());
            v2.setName(this.name + "-" + v2.getId());
            v2.setContextClassLoader(this.getClass().getClassLoader());
            return v2;
        });
    }

    public void removeThread(Thread param1) {
        this.threads.remove(param1);
    }

    @Override
   public void dump(Appendable param1, String param2) throws IOException {
      var v3 = new ArrayList(this.getMaxThreads());

      for (Thread v5 : this.threads) {
         var v6 = v5.getStackTrace();
         var v7 = this.getThreadStatus(v6);
         var v8 = String.format("%s %s tid=%d prio=%d", v5.getName(), v5.getState(), v5.getId(), v5.getPriority());
         if (!StringCache.isAscii(v7)) {
            v3.add(v8 + " " + v7);
         } else if (this.isDetailedDump()) {
            v3.add((Dumpable)(param2x, param3) -> {
               param2x.append(param3).append(v8).append(System.lineSeparator());
               for (StackTraceElement var10 : v6) {
                  param2x.append(param3).append("\tat ").append(var10.toString()).append(System.lineSeparator());
               }
            });
         } else {
            v3.add(v8 + " @ " + (v6.length > 0 ? v6[0].toString() : "???"));
         }
      }

      var var9 = new DumpRecord("threads", v3);
      if (this.isDetailedDump()) {
         this.dumpObjects(param1, param2, var9, new DumpRecord("jobs", new ArrayList<>(this.getQueue())));
      } else {
         this.dumpObjects(param1, param2, var9);
      }
   }

    private final String getThreadStatus(StackTraceElement[] param1) {
        StackTraceElement v4;
        int v2 = param1.length;
        int v3 = 0;
        boolean bl = true;
        do {
            if (!bl || (bl = false) || !true) {
                ++v3;
            }
            if (v3 >= v2) {
                return "";
            }
            v4 = param1[v3];
            if ("idleJobPoll".equals(v4.getMethodName()) && v4.getClassName().equals(ThreadPoolRunner.class.getName())) {
                return "IDLE";
            }
            if ("reservedWait".equals(v4.getMethodName()) && v4.getClassName().endsWith("ReservedThread")) {
                return "RESERVED";
            }
            if (!"select".equals(v4.getMethodName()) || !v4.getClassName().endsWith("SelectorProducer")) continue;
            return "SELECTING";
        } while (!"accept".equals(v4.getMethodName()) || !v4.getClassName().contains("ServerConnector"));
        return "ACCEPTING";
    }

    public void runJob(Runnable param1) {
        param1.run();
    }

    public BlockingQueue<Runnable> getQueue() {
        return this.queue;
    }

    @Override
    public String toString() {
        long v1 = this.counters.get();
        int v3 = Math.max(0, PackedIntCounter.highOf(v1));
        int v4 = Math.max(0, PackedIntCounter.lowOf(v1));
        int v5 = this.getQueueSize();
        return String.format("%s[%s]@%x{%s,%d<=%d<=%d,i=%d,r=%d,q=%d}[%s]", this.getClass().getSimpleName(), this.name, this.hashCode(), this.getState(), this.getMinThreads(), v3, this.getMaxThreads(), v4, this.getReservedThreads(), v5, this.tryExecutor);
    }

    private static /* synthetic */ void dumpThread(String param0, StackTraceElement[] param1, Appendable param2, String param3) throws IOException {
        Dumpable.dump(param2, param3, param0, param1);
    }

    public static /* synthetic */ BlockingQueue accessQueue(QueuedThreadPool param0) {
        return param0.queue;
    }

    public static /* synthetic */ Logger accessLog() {
        return LOG;
    }

    public static /* synthetic */ boolean accessUpdateCounts(QueuedThreadPool param0, int param1, int param2) {
        return param0.updateCounts(param1, param2);
    }

    public static /* synthetic */ int accessMinThreads(QueuedThreadPool param0) {
        return param0.minThreads;
    }

    public static /* synthetic */ AtomicLong accessLastShrinkTime(QueuedThreadPool param0) {
        return param0.lastShrinkTime;
    }

    public static /* synthetic */ void accessStartThreads(QueuedThreadPool param0) {
        param0.startThreads();
    }
}


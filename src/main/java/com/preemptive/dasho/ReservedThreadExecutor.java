package com.preemptive.dasho;

import com.preemptive.dasho.AvailableProcessors;
import com.preemptive.dasho.DumpRecord;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.PackedIntCounter;
import com.preemptive.dasho.ResourceLoader;
import java.io.IOException;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import org.eclipse.jetty.util.annotation.ManagedObject;
import org.eclipse.jetty.util.component.AbstractLifeCycle;
import org.eclipse.jetty.util.component.Dumpable;
import org.eclipse.jetty.util.thread.ThreadPool;
import org.eclipse.jetty.util.thread.ThreadPoolBudget;
import org.eclipse.jetty.util.thread.TryExecutor;

@ManagedObject(value="A pool for reserved threads")
public class ReservedThreadExecutor
extends AbstractLifeCycle
implements TryExecutor,
Dumpable {
    private static final Logger LOG = ResourceLoader.getLogger(ReservedThreadExecutor.class);
    private static final long IDLE_TIMEOUT_NANOS = TimeUnit.MINUTES.toNanos(1L);
    private static final Runnable STOP = new Runnable(){

        public void run() {
        }

        public String toString() {
            return "STOP";
        }
    };
    private final Executor executor;
    private final int capacity;
    private final Set<ReservedThread> reservedThreads = ConcurrentHashMap.newKeySet();
    private final SynchronousQueue<Runnable> queue = new SynchronousQueue(false);
    private final PackedIntCounter budget = new PackedIntCounter();
    private final AtomicLong threadCount = new AtomicLong(System.nanoTime());
    private ThreadPoolBudget.Lease lease;
    private long idleTimestamp = IDLE_TIMEOUT_NANOS;

    public ReservedThreadExecutor(Executor param1, int param2) {
        this.executor = param1;
        this.capacity = ReservedThreadExecutor.create(param1, param2);
        if (LOG.isDebugEnabled()) {
            LOG.debug("{}", this);
        }
    }

    private static int create(Executor param0, int param1) {
        if (param1 >= 0) {
            return param1;
        }
        int v2 = AvailableProcessors.getAvailableProcessors();
        if (param0 instanceof ThreadPool.SizedThreadPool) {
            int v3 = ((ThreadPool.SizedThreadPool)param0).getMaxThreads();
            return Math.max(1, Math.min(v2, v3 / 10));
        }
        return v2;
    }

    public Executor getExecutor() {
        return this.executor;
    }

    public void setIdleTimeout(long param1, TimeUnit param3) {
        if (this.isRunning()) {
            throw new IllegalStateException();
        }
        this.idleTimestamp = param1 > 0L && param3 != null ? param3.toNanos(param1) : IDLE_TIMEOUT_NANOS;
    }

    @Override
    public void doStart() throws Exception {
        this.lease = ThreadPoolBudget.check(this.getExecutor(), this, this.capacity);
        this.budget.setValue(0, 0);
        super.doStart();
    }

    @Override
    public void doStop22() throws Exception {
        if (this.lease != null) {
            this.lease.close();
        }
        super.doStop22();
        int v1 = this.budget.getAndSetLow(-1);
        int v2 = 0;
        while (true) {
            if (v2 >= v1) {
                this.reservedThreads.stream().filter(param0 -> ((ReservedThread)param0).isReserved()).map(param0 -> ((ReservedThread)param0).thread).filter(Objects::nonNull).forEach(Thread::interrupt);
                this.reservedThreads.clear();
                this.budget.getAndSetHigh(0);
                return;
            }
            Thread.yield();
            this.queue.offer(STOP);
            ++v2;
        }
    }

    @Override
    public void execute(Runnable param1) throws RejectedExecutionException {
        this.executor.execute(param1);
    }

    @Override
    public boolean tryExecute(Runnable param1) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("{} tryExecute {}", this, param1);
        }
        if (param1 == null) {
            return false;
        }
        boolean v2 = this.queue.offer(param1);
        int v3 = this.budget.getLow();
        while (true) {
            if (!v2 || v3 <= 0 || this.budget.compareAndSetHigh(v3, v3 += -1)) {
                if (v3 != 0) return v2;
                if (param1 == STOP) return v2;
                this.stopReservedThreads();
                return v2;
            }
            v3 = this.budget.getLow();
        }
    }

    private final void stopReservedThreads() {
        int v4;
        int v3;
        long v1;
        do {
            v1 = this.budget.get();
            v3 = PackedIntCounter.highOf(v1);
            v4 = PackedIntCounter.lowOf(v1);
            if (v4 < 0) return;
            if (v3 + v4 >= this.capacity) {
                return;
            }
            if (v4 != 0) continue;
            this.threadCount.set(System.nanoTime());
        } while (!this.budget.compareAndSetValue(v1, v3 + 1, v4));
        if (LOG.isDebugEnabled()) {
            LOG.debug("{} startReservedThread p={}", this, v3 + 1);
        }
        try {
            ReservedThread v5 = new ReservedThread();
            this.reservedThreads.add(v5);
            this.executor.execute(v5);
            return;
        }
        catch (Throwable v5) {
            this.budget.add(-1, 0);
            LOG.fatal(v5);
            return;
        }
    }

    @Override
    public void dump(Appendable param1, String param2) throws IOException {
        Dumpable.dump(param1, param2, this, new DumpRecord("threads", this.reservedThreads.stream().filter(param0 -> ((ReservedThread)param0).isReserved()).collect(Collectors.toList())));
    }

    @Override
    public String toString() {
        return String.format("%s@%x{reserved=%d/%d,pending=%d}", this.getClass().getSimpleName(), this.hashCode(), this.budget.getLow(), this.capacity, this.budget.getHigh());
    }

    public static /* synthetic */ int access$getCapacity(ReservedThreadExecutor param0) {
        return param0.capacity;
    }

    public static /* synthetic */ AtomicLong access$getThreadCount(ReservedThreadExecutor param0) {
        return param0.threadCount;
    }

    public static /* synthetic */ Set access$getReservedThreads(ReservedThreadExecutor param0) {
        return param0.reservedThreads;
    }

    private class ReservedThread
    implements Runnable {
        private volatile State2 state = State2.PENDING;
        private volatile Thread thread;

        private ReservedThread() {
        }

        private final boolean isReserved() {
            if (this.state != State2.RESERVED) return false;
            return true;
        }

        private final Runnable getTask() {
            if (LOG.isDebugEnabled()) {
                LOG.debug("{} waiting {}", this, ReservedThreadExecutor.this);
            }
            while (true) {
                block8: {
                    if (ReservedThreadExecutor.this.budget.getLow() < 0) {
                        this.state = State2.STOPPED;
                        return STOP;
                    }
                    Runnable v1;
                    try {
                        v1 = (Runnable)ReservedThreadExecutor.this.queue.poll(ReservedThreadExecutor.this.idleTimestamp, TimeUnit.NANOSECONDS);
                    }
                    catch (InterruptedException v1x) {
                        LOG.fatal(v1x);
                        continue;
                    }
                    if (LOG.isDebugEnabled()) {
                        LOG.debug("{} task={} {}", this, v1, ReservedThreadExecutor.this);
                    }
                    if (v1 == null) break block8;
                    return v1;
                }
                int v2 = ReservedThreadExecutor.this.budget.getLow();
                while (v2 > 0 && !ReservedThreadExecutor.this.budget.compareAndSetHigh(v2, v2 += -1)) {
                    v2 = ReservedThreadExecutor.this.budget.getLow();
                }
                this.state = v2 >= 0 ? State2.IDLE : State2.STOPPED;
                return STOP;
            }
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         * Unable to fully structure code
         */
      public void run() {
      }

        public String toString() {
            return String.format("%s@%x{%s,thread=%s}", new Object[]{this.getClass().getSimpleName(), this.hashCode(), this.state, this.thread});
        }

    }

    private static enum State2 {
        PENDING,
        RESERVED,
        RUNNING,
        IDLE,
        STOPPED;

    }

    public static PackedIntCounter access$getBudget(ReservedThreadExecutor inst) {
        return inst.budget;
    }

    public static long access$getIdleTimestamp(ReservedThreadExecutor inst) {
        return inst.idleTimestamp;
    }

    public static SynchronousQueue access$getQueue(ReservedThreadExecutor inst) {
        return inst.queue;
    }

    public static Runnable access$getStopRunnable() {
        return STOP;
    }
}

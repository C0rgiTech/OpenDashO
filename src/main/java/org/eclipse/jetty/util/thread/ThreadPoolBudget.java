package org.eclipse.jetty.util.thread;

import com.preemptive.dasho.Logger;
import com.preemptive.dasho.ResourceLoader;
import java.io.Closeable;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import org.eclipse.jetty.util.annotation.ManagedAttribute;
import org.eclipse.jetty.util.annotation.ManagedObject;
import org.eclipse.jetty.util.thread.ThreadPool;

@ManagedObject
public class ThreadPoolBudget {
    private static final Logger LOG = ResourceLoader.getLogger(ThreadPoolBudget.class);
    private static final Lease NULL_LEASE = new Lease(){

        @Override
        public void close() {
        }

        @Override
        public int getThreads() {
            return 0;
        }
    };
    private final Set<Leased> leases = new CopyOnWriteArraySet<Leased>();
    private final AtomicBoolean lowThreadsWarned = new AtomicBoolean();
    private final ThreadPool.SizedThreadPool pool;
    private final int warnAtThreads;

    public ThreadPoolBudget(ThreadPool.SizedThreadPool param1) {
        this.pool = param1;
        this.warnAtThreads = -1;
    }

    public ThreadPool.SizedThreadPool getThreadPool() {
        return this.pool;
    }

    @ManagedAttribute(value="the number of threads leased to components")
    public int getLeasedThreads() {
        return this.leases.stream().mapToInt(Lease::getThreads).sum();
    }

    public void reset() {
        this.leases.clear();
        this.lowThreadsWarned.set(false);
    }

    public Lease leaseTo(Object param1, int param2) {
        Leased v3 = new Leased(param1, param2);
        this.leases.add(v3);
        try {
            ThreadPoolBudget threadPoolBudget = this;
            threadPoolBudget.check(threadPoolBudget.pool.getMaxThreads());
            return v3;
        }
        catch (IllegalStateException v4) {
            v3.close();
            throw v4;
        }
    }

    public boolean check(int param1) throws IllegalStateException {
        int v2 = this.getLeasedThreads();
        int v3 = param1 - v2;
        if (v3 <= 0) {
            this.logLeases();
            throw new IllegalStateException(String.format("Insufficient configured threads: required=%d < max=%d for %s", v2, param1, this.pool));
        }
        if (v3 >= this.warnAtThreads) return true;
        if (!this.lowThreadsWarned.compareAndSet(false, true)) return false;
        this.logLeases();
        LOG.info("Low configured threads: (max={} - required={})={} < warnAt={} for {}", param1, v2, v3, this.warnAtThreads, this.pool);
        return false;
    }

    private final void logLeases() {
        this.leases.forEach(param1 -> LOG.info("{} requires {} threads from {}", ((Leased)param1).component, param1.getThreads(), this.pool));
    }

    public static Lease check(Executor param0, Object param1, int param2) {
        ThreadPoolBudget v3;
        if (param0 instanceof ThreadPool.SizedThreadPool && (v3 = ((ThreadPool.SizedThreadPool)param0).getThreadPoolBudget()) != null) {
            return v3.leaseTo(param1, param2);
        }
        return NULL_LEASE;
    }

    public class Leased
    implements Lease {
        private final Object component;
        private final int threads;

        private Leased(Object param2, int param3) {
            this.component = param2;
            this.threads = param3;
        }

        @Override
        public int getThreads() {
            return this.threads;
        }

        @Override
        public void close() {
            ThreadPoolBudget.this.leases.remove(this);
            ThreadPoolBudget.this.lowThreadsWarned.set(false);
        }

    }

    public static interface Lease
    extends Closeable {
        public int getThreads();
    }

    public static Set access$000(ThreadPoolBudget inst) {
        return inst.leases;
    }

    public static AtomicBoolean access$100(ThreadPoolBudget inst) {
        return inst.lowThreadsWarned;
    }
}

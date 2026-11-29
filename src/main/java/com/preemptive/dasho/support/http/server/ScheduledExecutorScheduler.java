package com.preemptive.dasho.support.http.server;

import com.preemptive.dasho.support.concurrent.BlockingAware;
import com.preemptive.dasho.support.logging.Logger;
import com.preemptive.dasho.support.concurrent.ShutdownRegistry;
import java.io.Closeable;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.LongAdder;
import org.eclipse.jetty.util.annotation.ManagedAttribute;
import org.eclipse.jetty.util.annotation.ManagedObject;
import org.eclipse.jetty.util.component.ContainerLifeCycle;
import org.eclipse.jetty.util.thread.TryExecutor;

@ManagedObject(value="eat what you kill execution strategy")
public class ScheduledExecutorScheduler
extends ContainerLifeCycle
implements ShutdownRegistry,
Runnable {
    private static final Logger totalTasks = ResourceLoader.getLogger(ScheduledExecutorScheduler.class);
    private final LongAdder executedTasks = new LongAdder();
    private final LongAdder completedTasks = new LongAdder();
    private final LongAdder pendingTasks = new LongAdder();
    private final LongAdder executor = new LongAdder();
    private final ShutdownRegistry.ShutdownTask taskQueue;
    private final Executor scheduler;
    private final TryExecutor started;
    private TaskSchedulingMode runCount = TaskSchedulingMode.IDLE;
    private boolean currentTask;

    public ScheduledExecutorScheduler(ShutdownRegistry.ShutdownTask param1, Executor param2) {
        this.taskQueue = param1;
        this.scheduler = param2;
        this.started = TryExecutor.asExecutor(param2);
        this.addBean(this.taskQueue);
        this.addBean(this.started);
        if (totalTasks.isDebugEnabled()) {
            totalTasks.debug("{} created", this);
        }
    }

    public void run() {
        this.setStarted(true);
    }

    @Override
    public void runShutdownHooks() {
        this.setStarted(false);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private final void setStarted(boolean param1) {
        if (totalTasks.isDebugEnabled()) {
            totalTasks.debug("{} tryProduce {}", this, param1);
        }
        synchronized (this) {
            boolean v2;
            if (param1) {
                this.currentTask = false;
            }
            switch (this.runCount) {
                default: {
                    // ** MonitorExit[v2] (shouldn't be in output)
                    return;
                }
                case IDLE: {
                    this.runCount = TaskSchedulingMode.PRODUCING;
                    // ** MonitorExit[v2] (shouldn't be in output)
                    v2 = BlockingAware.isNonBlockingContext();
                    break;
                }
                case PRODUCING: {
                    this.runCount = TaskSchedulingMode.REPRODUCING;
                    // ** MonitorExit[v2] (shouldn't be in output)
                    return;
                }
            }
            while (this.isRunning()) {
                try {
                    if (!this.stop(v2)) return;
                }
                catch (Throwable v3) {
                    totalTasks.debug(v3);
                }
            }
            return;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Reconstructed from bytecode a/pbz.n(Z)Z (DashO flattened control flow).
     * Consume one task, classify it with BlockingAware.behaviorOf, choose a TaskExecutionMode
     * while honouring the IDLE/PRODUCING/REPRODUCING state machine, then dispatch it.
     * The return value is the "keep producing" answer for the driving run() loop.
     */
    private final boolean stop(boolean param1) {
        TaskExecutionMode v3;
        Runnable v2 = this.takeTask();
        if (v2 == null) {
            synchronized (this) {
                switch (this.runCount) {
                    case PRODUCING: {
                        this.runCount = TaskSchedulingMode.IDLE;
                        return false;
                    }
                    case REPRODUCING: {
                        this.runCount = TaskSchedulingMode.PRODUCING;
                        return true;
                    }
                    default: {
                        throw new IllegalStateException(this.getDumpString());
                    }
                }
            }
        }
        if (param1) {
            switch (BlockingAware.behaviorOf(v2)) {
                case NON_BLOCKING: {
                    v3 = TaskExecutionMode.PRODUCE_CONSUME;
                    break;
                }
                case EITHER: {
                    v3 = TaskExecutionMode.PRODUCE_INVOKE_CONSUME;
                    break;
                }
                default: {
                    v3 = TaskExecutionMode.PRODUCE_EXECUTE_CONSUME;
                    break;
                }
            }
        } else {
            switch (BlockingAware.behaviorOf(v2)) {
                case NON_BLOCKING: {
                    v3 = TaskExecutionMode.PRODUCE_CONSUME;
                    break;
                }
                case EITHER: {
                    synchronized (this) {
                        if (this.currentTask) {
                            this.runCount = TaskSchedulingMode.IDLE;
                            v3 = TaskExecutionMode.EXECUTE_PRODUCE_CONSUME;
                        } else if (this.started.tryExecute(this)) {
                            this.currentTask = true;
                            this.runCount = TaskSchedulingMode.IDLE;
                            v3 = TaskExecutionMode.EXECUTE_PRODUCE_CONSUME;
                        } else {
                            v3 = TaskExecutionMode.PRODUCE_INVOKE_CONSUME;
                        }
                    }
                    break;
                }
                case BLOCKING: {
                    synchronized (this) {
                        if (this.currentTask) {
                            this.runCount = TaskSchedulingMode.IDLE;
                            v3 = TaskExecutionMode.EXECUTE_PRODUCE_CONSUME;
                        } else if (this.started.tryExecute(this)) {
                            this.currentTask = true;
                            this.runCount = TaskSchedulingMode.IDLE;
                            v3 = TaskExecutionMode.EXECUTE_PRODUCE_CONSUME;
                        } else {
                            v3 = TaskExecutionMode.PRODUCE_EXECUTE_CONSUME;
                        }
                    }
                    break;
                }
                default: {
                    throw new IllegalStateException(this.toString());
                }
            }
        }
        if (totalTasks.isDebugEnabled()) {
            totalTasks.debug("{} m={} t={}/{}", this, v3, v2, BlockingAware.behaviorOf(v2));
        }
        switch (v3) {
            case PRODUCE_CONSUME: {
                this.executedTasks.increment();
                this.execute(v2);
                return true;
            }
            case PRODUCE_INVOKE_CONSUME: {
                this.completedTasks.increment();
                this.submit(v2);
                return true;
            }
            case PRODUCE_EXECUTE_CONSUME: {
                this.pendingTasks.increment();
                this.scheduleTask(v2);
                return true;
            }
            case EXECUTE_PRODUCE_CONSUME: {
                this.executor.increment();
                this.execute(v2);
                synchronized (this) {
                    if (this.runCount != TaskSchedulingMode.IDLE) return false;
                    this.runCount = TaskSchedulingMode.PRODUCING;
                    return true;
                }
            }
            default: {
                throw new IllegalStateException(this.toString());
            }
        }
    }

    private final void execute(Runnable param1) {
        try {
            param1.run();
        }
        catch (Throwable v2) {
            totalTasks.debug(v2);
        }
    }

    private final void submit(Runnable param1) {
        try {
            BlockingAware.runNonBlocking(param1);
            return;
        }
        catch (Throwable v2) {
            totalTasks.debug(v2);
            return;
        }
    }

    private final Runnable takeTask() {
        Runnable runnable;
        try {
            runnable = this.taskQueue.getHook();
        }
        catch (Throwable v1) {
            totalTasks.debug(v1);
            return null;
        }
        return runnable;
    }

    private final void scheduleTask(Runnable param1) {
        block5: {
            RejectedExecutionException v22 = null;
            block4: {
                try {
                    this.scheduler.execute(param1);
                    return;
                }
                catch (RejectedExecutionException v22x) {
                    if (!this.isRunning()) break block4;
                    totalTasks.debug(v22x);
                    break block5;
                }
            }
            totalTasks.fatal(v22);
        }
        if (!(param1 instanceof Closeable)) return;
        try {
            ((Closeable)((Object)param1)).close();
            return;
        }
        catch (Throwable v3) {
            totalTasks.fatal(v3);
            return;
        }
    }

    @ManagedAttribute(value="number of tasks consumed with PC mode", readonly=true)
    public long getTotalCount() {
        return this.executedTasks.longValue();
    }

    @ManagedAttribute(value="number of tasks executed with PIC mode", readonly=true)
    public long getExecutedCount() {
        return this.completedTasks.longValue();
    }

    @ManagedAttribute(value="number of tasks executed with PEC mode", readonly=true)
    public long getPendingCount() {
        return this.pendingTasks.longValue();
    }

    @ManagedAttribute(value="number of tasks consumed with EPC mode", readonly=true)
    public long getCompletedCount() {
        return this.executor.longValue();
    }

    @Override
    public String toString() {
        ScheduledExecutorScheduler v1 = this;
        synchronized (v1) {
            return this.getDumpString();
        }
    }

    public String getDumpString() {
        StringBuilder v1 = new StringBuilder();
        this.dumpStatistics(v1);
        this.dumpCounters(v1);
        return v1.toString();
    }

    private final void dumpStatistics(StringBuilder param1) {
        param1.append(this.getClass().getSimpleName());
        param1.append('@');
        param1.append(Integer.toHexString(this.hashCode()));
        param1.append('/');
        param1.append(this.taskQueue);
        param1.append('/');
    }

    private final void dumpCounters(StringBuilder param1) {
        param1.append((Object)this.runCount);
        param1.append("/p=");
        param1.append(this.currentTask);
        param1.append('/');
        param1.append(this.started);
        param1.append("[pc=");
        param1.append(this.getTotalCount());
        param1.append(",pic=");
        param1.append(this.getExecutedCount());
        param1.append(",pec=");
        param1.append(this.getPendingCount());
        param1.append(",epc=");
        param1.append(this.getCompletedCount());
        param1.append("]");
        param1.append("@");
        param1.append(DateTimeFormatter.ISO_OFFSET_DATE_TIME.format(ZonedDateTime.now()));
    }

    private static enum TaskExecutionMode {
        PRODUCE_CONSUME,
        PRODUCE_INVOKE_CONSUME,
        PRODUCE_EXECUTE_CONSUME,
        EXECUTE_PRODUCE_CONSUME;

    }

    private static enum TaskSchedulingMode {
        IDLE,
        PRODUCING,
        REPRODUCING;

    }
}

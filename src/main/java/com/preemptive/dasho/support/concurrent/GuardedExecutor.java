package com.preemptive.dasho.support.concurrent;

import com.preemptive.dasho.support.http.server.ResourceLoader;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

public class GuardedExecutor
implements Executor {
    private final AtomicReference<ExecutorTask> lastFailure = new AtomicReference();

    @Override
    public void execute(Runnable param1) {
        ExecutorTask v2 = new ExecutorTask(param1);
        ExecutorTask v3 = this.lastFailure.getAndSet(v2);
        if (v3 == null) {
            this.trackTask(v2);
            return;
        }
        v3.reference.lazySet(v2);
    }

    public void executeGuarded(Runnable param1, Throwable param2) {
        if (param1 instanceof RunnableConsumer) {
            ((RunnableConsumer)param1).accept(param2);
        }
        ResourceLoader.getLogger(param1.getClass()).debug(param2);
    }

    private final void trackTask(ExecutorTask param1) {
        while (param1 != null) {
            try {
                param1.runnable.run();
            }
            catch (Throwable v23) {
                this.executeGuarded(param1.runnable, v23);
            }
            if (this.lastFailure.compareAndSet(param1, null)) {
                param1 = null;
                continue;
            }
            ExecutorTask v22 = (ExecutorTask)param1.reference.get();
            while (v22 == null) {
                Thread.yield();
                v22 = (ExecutorTask)param1.reference.get();
            }
            param1 = v22;
        }
    }

    public static interface RunnableConsumer
    extends Runnable,
    Consumer<Throwable> {
    }

    private class ExecutorTask {
        private final Runnable runnable;
        private final AtomicReference<ExecutorTask> reference = new AtomicReference();

        public ExecutorTask(Runnable param2) {
            this.runnable = param2;
        }
    }
}

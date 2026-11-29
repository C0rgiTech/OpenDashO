package com.preemptive.dasho.support.concurrent;

import com.preemptive.dasho.support.http.server.CompletedFuture;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicReference;

public interface CancellableTask {
    public Future<Void> startTask();

    public boolean isRunning();

    public static class LazyCancellableTask
    implements CancellableTask {
        private final AtomicReference<CompletedFuture> future = new AtomicReference();

        public CompletedFuture createFuture() {
            return CompletedFuture.EMPTY_RESULT;
        }

        @Override
        public Future<Void> startTask() {
            return this.future.updateAndGet(param1 -> {
                CompletedFuture completedFuture;
                if (param1 == null) {
                    completedFuture = this.createFuture();
                    return completedFuture;
                }
                completedFuture = param1;
                return completedFuture;
            });
        }

        @Override
        public boolean isRunning() {
            if (this.future.get() == null) return false;
            return true;
        }

        public void cancel() {
            CompletedFuture v1 = this.future.getAndSet(null);
            if (v1 != null && !v1.isDone()) {
                v1.cancel(true);
            }
        }
    }
}

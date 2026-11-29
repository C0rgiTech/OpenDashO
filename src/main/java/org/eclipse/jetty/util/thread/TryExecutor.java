package org.eclipse.jetty.util.thread;

import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;

public interface TryExecutor
extends Executor {
    public static final TryExecutor NO_TRY = new TryExecutor(){

        @Override
        public boolean tryExecute(Runnable param1) {
            return false;
        }

        public String toString() {
            return "NO_TRY";
        }
    };

    public boolean tryExecute(Runnable var1);

    @Override
    default public void execute(Runnable param1) {
        if (!this.tryExecute(param1)) {
            throw new RejectedExecutionException();
        }
    }

    public static TryExecutor asExecutor(Executor param0) {
        if (param0 instanceof TryExecutor) {
            return (TryExecutor)param0;
        }
        return new NoTryExecutor(param0);
    }

    public static class NoTryExecutor
    implements TryExecutor {
        private final Executor executor;

        public NoTryExecutor(Executor param1) {
            this.executor = param1;
        }

        @Override
        public void execute(Runnable param1) {
            this.executor.execute(param1);
        }

        @Override
        public boolean tryExecute(Runnable param1) {
            return false;
        }

        public String toString() {
            return String.format("%s@%x[%s]", this.getClass().getSimpleName(), this.hashCode(), this.executor);
        }
    }
}


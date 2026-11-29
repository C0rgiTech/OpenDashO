package com.preemptive.dasho;

import com.preemptive.dasho.Logger;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.ScheduledTaskExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.eclipse.jetty.util.component.Destroyable;

public abstract class AdaptiveExecutionStrategy
implements Destroyable {
    private static final Logger strategy = ResourceLoader.getLogger(AdaptiveExecutionStrategy.class);
    private static final ExecutionStatePair executionState = new ExecutionStatePair(Long.MAX_VALUE, null);
    private static final ScheduledTaskExecutor.ScheduledTask subtask = () -> false;
    private final ScheduledTaskExecutor idle;
    private final AtomicReference<ExecutionStatePair> shutdown = new AtomicReference<ExecutionStatePair>(executionState);

    public AdaptiveExecutionStrategy(ScheduledTaskExecutor param1) {
        this.idle = param1;
    }

   public boolean tryProduce(long param1, TimeUnit param3) {
      long v4 = System.nanoTime();
      long v6 = v4 + param3.toNanos(param1);
      AdaptiveExecutionStrategy.ExecutionTask v8 = null;

      AdaptiveExecutionStrategy.ExecutionStatePair v9;
      boolean v10;
      AdaptiveExecutionStrategy.ExecutionTask v11;
      do {
         v9 = this.shutdown.get();
         v10 = v9.pending != Long.MAX_VALUE;
         v11 = v9.executing;
         if (v11 == null || v11.next > v6) {
            v11 = v8 = new AdaptiveExecutionStrategy.ExecutionTask(v6, v11);
         }
      } while (!this.shutdown.compareAndSet(v9, new AdaptiveExecutionStrategy.ExecutionStatePair(v6, v11)));

      if (strategy.isDebugEnabled()) {
         strategy.debug(
            "Installed timeout in {} ms, {} wake up in {} ms",
            param3.toMillis(param1),
            v8 != null ? "new" : "existing",
            TimeUnit.NANOSECONDS.toMillis(v11.next - v4)
         );
      }

      if (v8 != null) {
         v8.run(v4);
      }

      return v10;
   }

    public boolean isIdle() {
        boolean v2;
        ExecutionTask v3;
        ExecutionStatePair v4;
        ExecutionStatePair v1;
        do {
            v2 = (v1 = this.shutdown.get()).pending != Long.MAX_VALUE;
        } while (!this.shutdown.compareAndSet(v1, v4 = (v3 = v1.executing) == null ? executionState : new ExecutionStatePair(Long.MAX_VALUE, v3)));
        return v2;
    }

    public abstract void expired();

    @Override
    public void destroy() {
        ExecutionTask v2;
        ExecutionStatePair v1 = this.shutdown.getAndSet(executionState);
        if (v1 == null) {
            return;
        }
        ExecutionTask executionTask = v2 = v1.executing;
        while (v2 != null) {
            v2.cancel();
            v2 = v2.pending;
        }
        return;
    }

    public static /* synthetic */ AtomicReference getSubtaskReference(AdaptiveExecutionStrategy param0) {
        return param0.shutdown;
    }

    public static /* synthetic */ ExecutionStatePair getStatePair() {
        return executionState;
    }

    private class ExecutionTask
    implements Runnable {
        private final AtomicReference<ScheduledTaskExecutor.ScheduledTask> previous = new AtomicReference();
        private final long next;
        private final ExecutionTask pending;

        private ExecutionTask(long param2, ExecutionTask param4) {
            this.next = param2;
            this.pending = param4;
        }

        private final void run(long param1) {
            this.previous.compareAndSet(null, AdaptiveExecutionStrategy.this.idle.schedule(this, this.next - param1, TimeUnit.NANOSECONDS));
        }

        private final void cancel() {
            ScheduledTaskExecutor.ScheduledTask v1 = this.previous.getAndSet(subtask);
            if (v1 != null) {
                v1.cancel();
            }
        }

        @Override
      public void run() {
         long v1 = System.nanoTime();
         AdaptiveExecutionStrategy.ExecutionTask v3 = null;
         boolean v4 = false;

         AdaptiveExecutionStrategy.ExecutionStatePair v5;
         AdaptiveExecutionStrategy.ExecutionStatePair v7;
         do {
            v5 = AdaptiveExecutionStrategy.this.shutdown.get();
            var v6 = v5.executing;

            while (v6 != null && v6 != this) {
               v6 = v6.pending;
            }

            if (v6 == null) {
               return;
            }

            v6 = v6.pending;
            if (v5.pending <= v1) {
               v4 = true;
               v7 = v6 == null ? AdaptiveExecutionStrategy.executionState : new AdaptiveExecutionStrategy.ExecutionStatePair(Long.MAX_VALUE, v6);
            } else if (v5.pending != Long.MAX_VALUE) {
               if (v6 == null || v6.next >= v5.pending) {
                  v6 = v3 = AdaptiveExecutionStrategy.this.new ExecutionTask(v5.pending, v6);
               }

               v7 = new AdaptiveExecutionStrategy.ExecutionStatePair(v5.pending, v6);
            } else {
               v7 = v6 == null ? AdaptiveExecutionStrategy.executionState : new AdaptiveExecutionStrategy.ExecutionStatePair(Long.MAX_VALUE, v6);
            }
         } while (!AdaptiveExecutionStrategy.this.shutdown.compareAndSet(v5, v7));

         if (v3 != null) {
            v3.run(v1);
         }

         if (v4) {
            AdaptiveExecutionStrategy.this.expired();
         }
      }

        public String toString() {
            return String.format("%s@%x:%dms->%s", this.getClass().getSimpleName(), this.hashCode(), this.next == Long.MAX_VALUE ? this.next : TimeUnit.NANOSECONDS.toMillis(this.next - System.nanoTime()), this.pending);
        }

        public static /* synthetic */ long subtract(ExecutionTask param0) {
            return param0.next;
        }

        public static /* synthetic */ void merge(ExecutionTask param0, long param1) {
            param0.run(param1);
        }
    }

    private static class ExecutionStatePair {
        private final long pending;
        private final ExecutionTask executing;

        private ExecutionStatePair(long param1, ExecutionTask param3) {
            this.pending = param1;
            this.executing = param3;
        }

        public String toString() {
            return String.format("%s@%x:%dms,%s", this.getClass().getSimpleName(), this.hashCode(), TimeUnit.NANOSECONDS.toMillis(this.pending - System.nanoTime()), this.executing);
        }

    }
}


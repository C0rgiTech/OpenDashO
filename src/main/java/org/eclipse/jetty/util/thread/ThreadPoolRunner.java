package org.eclipse.jetty.util.thread;

import java.util.concurrent.TimeUnit;

public class ThreadPoolRunner implements Runnable {
    private final QueuedThreadPool this$0;
    ThreadPoolRunner(QueuedThreadPool param1) {
      this.this$0 = param1;
   }

   private final Runnable take(long param1) throws InterruptedException {
      return param1 <= 0L
         ? (Runnable)QueuedThreadPool.accessQueue(this.this$0).take()
         : (Runnable)QueuedThreadPool.accessQueue(this.this$0).poll(param1, TimeUnit.MILLISECONDS);
   }

   @Override
   public void run() {
      if (QueuedThreadPool.accessLog().isDebugEnabled()) {
         QueuedThreadPool.accessLog().debug("Runner started for {}", this.this$0);
      }

      boolean v1 = true;

      try {
         Runnable v2 = null;

         while (QueuedThreadPool.accessUpdateCounts(this.this$0, 0, v2 == null ? 0 : 1)) {
            v1 = true;

            try {
               v2 = (Runnable)QueuedThreadPool.accessQueue(this.this$0).poll();
               if (v2 == null) {
                  long v3 = this.this$0.getIdleTimeout();
                  if (v3 > 0L && this.this$0.getThreads() > QueuedThreadPool.accessMinThreads(this.this$0)) {
                     long v5 = QueuedThreadPool.accessLastShrinkTime(this.this$0).get();
                     long v7 = System.nanoTime();
                     if (v7 - v5 > TimeUnit.MILLISECONDS.toNanos(v3) && QueuedThreadPool.accessLastShrinkTime(this.this$0).compareAndSet(v5, v7)) {
                        if (QueuedThreadPool.accessLog().isDebugEnabled()) {
                           QueuedThreadPool.accessLog().debug("shrinking {}", this.this$0);
                        }
                        break;
                     }
                  }

                  v2 = (Runnable)this.take(v3);
                  if (v2 == null) {
                     continue;
                  }
               }

               v1 = false;
               if (QueuedThreadPool.accessLog().isDebugEnabled()) {
                  QueuedThreadPool.accessLog().debug("run {} in {}", v2, this.this$0);
               }

               this.this$0.runJob(v2);
               if (QueuedThreadPool.accessLog().isDebugEnabled()) {
                  QueuedThreadPool.accessLog().debug("ran {} in {}", v2, this.this$0);
               }
            } catch (InterruptedException var21) {
               if (QueuedThreadPool.accessLog().isDebugEnabled()) {
                  QueuedThreadPool.accessLog().debug("interrupted {} in {}", v2, this.this$0);
               }

               QueuedThreadPool.accessLog().fatal(var21);
            } catch (Throwable var22) {
               QueuedThreadPool.accessLog().debug(var22);
            } finally {
               Thread.interrupted();
            }
         }
      } finally {
         var v12 = Thread.currentThread();
         this.this$0.removeThread(v12);
         QueuedThreadPool.accessUpdateCounts(this.this$0, -1, v1 ? -1 : 0);
         if (QueuedThreadPool.accessLog().isDebugEnabled()) {
            QueuedThreadPool.accessLog().debug("{} exited for {}", v12, this.this$0);
         }

         QueuedThreadPool.accessStartThreads(this.this$0);
      }
   }
}

package org.eclipse.jetty.util.thread;

import java.util.concurrent.Executor;
import org.eclipse.jetty.util.annotation.ManagedObject;
import org.eclipse.jetty.util.thread.ThreadPoolBudget;

@ManagedObject(value="Pool of Threads")
public interface ThreadPool
extends Executor {
    public void join() throws InterruptedException;

    public static interface SizedThreadPool
    extends ThreadPool {
        public int getMaxThreads();

        default public ThreadPoolBudget getThreadPoolBudget() {
            return null;
        }
    }
}


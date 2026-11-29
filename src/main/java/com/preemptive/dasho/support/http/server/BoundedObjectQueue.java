package com.preemptive.dasho.support.http.server;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import org.eclipse.jetty.util.component.AbstractLifeCycle;

public abstract class BoundedObjectQueue<T>
extends AbstractLifeCycle {
    private final Queue<T> queue;
    private final AtomicInteger elementCount = new AtomicInteger(0);
    private final int capacity;

    public BoundedObjectQueue(int param1) {
        this.capacity = param1;
        this.queue = this.capacity == 0 ? null : new ConcurrentLinkedQueue();
    }

    public abstract T createInstance();

    public abstract void reset(T var1);

    public abstract void destroy(T var1);

    public T poll() {
        T v1;
        if (this.capacity == 0) {
            v1 = this.createInstance();
            return v1;
        }
        v1 = this.queue.poll();
        if (v1 != null) {
            if (this.capacity <= 0) return v1;
            this.elementCount.decrementAndGet();
            return v1;
        }
        v1 = this.createInstance();
        return v1;
    }

    public void offer(T param1) {
        int v2;
        if (param1 == null) {
            return;
        }
        if (this.capacity != 0 && this.isRunning()) {
            if (this.capacity < 0) {
                this.destroy(param1);
                this.queue.add(param1);
                return;
            }
        } else {
            this.reset(param1);
            return;
        }
        do {
            if ((v2 = this.elementCount.get()) < this.capacity) continue;
            this.reset(param1);
            return;
        } while (!this.elementCount.compareAndSet(v2, v2 + 1));
        this.destroy(param1);
        this.queue.add(param1);
    }

    @Override
    public void doStop22() {
        T v1 = this.queue.poll();
        while (true) {
            if (v1 == null) {
                this.elementCount.set(0);
                return;
            }
            this.reset(v1);
            v1 = this.queue.poll();
        }
    }

    @Override
    public String toString() {
        StringBuilder v1 = new StringBuilder();
        v1.append(this.getClass().getSimpleName());
        v1.append('@').append(Integer.toHexString(this.hashCode()));
        v1.append('{').append(this.getState());
        v1.append(",size=").append(this.queue == null ? -1 : this.queue.size());
        v1.append(",capacity=").append(this.capacity <= 0 ? "UNLIMITED" : Integer.valueOf(this.capacity));
        v1.append('}');
        return v1.toString();
    }
}

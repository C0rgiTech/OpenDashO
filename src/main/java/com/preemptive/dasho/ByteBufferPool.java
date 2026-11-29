package com.preemptive.dasho;

import com.preemptive.dasho.ByteBufferUtil;
import java.nio.ByteBuffer;
import java.util.Objects;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.IntConsumer;

public interface ByteBufferPool {
    public ByteBuffer acquire(int var1, boolean var2);

    public void release(ByteBuffer var1);

    default public void recycle(ByteBuffer param1) {
    }

    default public ByteBuffer allocate(int param1, boolean param2) {
        return param2 ? ByteBufferUtil.allocateDirect(param1) : ByteBufferUtil.allocate(param1);
    }

    public static class PooledBufferAllocator {
        private final Queue<ByteBuffer> availableBuffers = new ConcurrentLinkedQueue<ByteBuffer>();
        private final ByteBufferPool pool;
        private final int bufferSize;
        private final int maxBuffers;
        private final AtomicInteger pooledCount;
        private final AtomicLong lastAccessNanos = new AtomicLong(System.nanoTime());
        private final IntConsumer sizeListener;

        public PooledBufferAllocator(ByteBufferPool param1, int param2, int param3, IntConsumer param4) {
            this.pool = param1;
            this.bufferSize = param2;
            this.maxBuffers = param3;
            this.pooledCount = param3 > 0 ? new AtomicInteger() : null;
            this.sizeListener = Objects.requireNonNull(param4);
        }

        public ByteBuffer poll() {
            ByteBuffer v1 = this.availableBuffers.poll();
            if (v1 != null) {
                if (this.pooledCount != null) {
                    this.pooledCount.decrementAndGet();
                }
                this.sizeListener.accept(-v1.capacity());
            }
            return v1;
        }

        public void offer(ByteBuffer param1) {
            block1: {
                this.clear();
                ByteBufferUtil.flip(param1);
                if (this.pooledCount != null && this.pooledCount.incrementAndGet() > this.maxBuffers) break block1;
                this.availableBuffers.offer(param1);
                this.sizeListener.accept(param1.capacity());
                return;
            }
            this.pooledCount.decrementAndGet();
        }

        public final void clear() {
            this.lastAccessNanos.lazySet(System.nanoTime());
        }

        public void reset() {
            ByteBuffer v2;
            int v1 = this.pooledCount == null ? 0 : this.pooledCount.get() - 1;
            while (v1 >= 0 && (v2 = this.poll()) != null) {
                if (this.pooledCount == null) continue;
                v1 += -1;
            }
        }

        public final boolean isExpired() {
            return this.availableBuffers.isEmpty();
        }

        public final int getPooledCount() {
            return this.availableBuffers.size();
        }

        public final long getIdleNanos() {
            return this.lastAccessNanos.get();
        }

        public String toString() {
            return String.format("%s@%x{capacity=%d, size=%d, maxSize=%d}", this.getClass().getSimpleName(), this.hashCode(), this.bufferSize, this.getPooledCount(), this.maxBuffers);
        }
    }
}


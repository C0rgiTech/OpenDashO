package com.preemptive.dasho.support.http.server;

import com.preemptive.dasho.support.io.ByteBufferPool;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import org.eclipse.jetty.util.annotation.ManagedAttribute;
import org.eclipse.jetty.util.annotation.ManagedObject;

@ManagedObject
public abstract class AbstractByteBufferPool
implements ByteBufferPool {
    private final int minCapacity;
    private final int maxQueueLength;
    private final long maxHeapMemory;
    private final long maxDirectMemory;
    private final AtomicLong heapMemory = new AtomicLong();
    private final AtomicLong directMemory = new AtomicLong();

    public AbstractByteBufferPool(int param1, int param2, long param3, long param5) {
        this.minCapacity = param1 <= 0 ? 1024 : param1;
        this.maxQueueLength = param2;
        this.maxHeapMemory = param3 != 0L ? param3 : Runtime.getRuntime().maxMemory() / 4L;
        this.maxDirectMemory = param5 != 0L ? param5 : Runtime.getRuntime().maxMemory() / 4L;
    }

    public int getMinCapacity() {
        return this.minCapacity;
    }

    public int getMaxQueueLength() {
        return this.maxQueueLength;
    }

    public void releaseWhileOverLimit(boolean param1, Consumer<Boolean> param2) {
        long v3 = param1 ? this.maxDirectMemory : this.maxHeapMemory;
        if (v3 > 0L) {
            while (this.getHeapMemory(param1) > v3) {
                param2.accept(param1);
            }
        }
    }

    @ManagedAttribute(value="The bytes retained by direct ByteBuffers")
    public long getMaxDirectMemory2() {
        return this.getHeapMemory(true);
    }

    @ManagedAttribute(value="The bytes retained by heap ByteBuffers")
    public long getMaxHeapMemory2() {
        return this.getHeapMemory(false);
    }

    @ManagedAttribute(value="The max num of bytes that can be retained from direct ByteBuffers")
    public long getMaxDirectMemory() {
        return this.maxDirectMemory;
    }

    @ManagedAttribute(value="The max num of bytes that can be retained from heap ByteBuffers")
    public long getMaxHeapMemory() {
        return this.maxHeapMemory;
    }

    public long getHeapMemory(boolean param1) {
        AtomicLong v2 = param1 ? this.directMemory : this.heapMemory;
        return v2.get();
    }

    public final IntConsumer counterFor(boolean param1) {
        return param1 ? this.directMemory::addAndGet : this.heapMemory::addAndGet;
    }
}

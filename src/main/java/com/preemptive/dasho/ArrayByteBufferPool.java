package com.preemptive.dasho;

import com.preemptive.dasho.AbstractByteBufferPool;
import com.preemptive.dasho.ByteBufferPool;
import com.preemptive.dasho.ByteBufferUtil;
import com.preemptive.dasho.DumpRecord;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.ResourceLoader;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.eclipse.jetty.util.annotation.ManagedObject;
import org.eclipse.jetty.util.component.Dumpable;

@ManagedObject
public class ArrayByteBufferPool
extends AbstractByteBufferPool
implements Dumpable {
    private static final Logger LOGGER = ResourceLoader.getLogger(ArrayByteBufferPool.class);
    private final int minCapacity;
    private final int maxCapacity;
    private final ByteBufferPool.PooledBufferAllocator[] heapBuckets;
    private final ByteBufferPool.PooledBufferAllocator[] directBuckets;
    private boolean statisticsEnabled = false;

    public ArrayByteBufferPool() {
        this(-1, -1, -1);
    }

    public ArrayByteBufferPool(int param1, int param2, int param3) {
        this(param1, param2, param3, -1, 0L, 0L);
    }

    public ArrayByteBufferPool(int param1, int param2, int param3, int param4, long param5, long param7) {
        super(param2, param4, param5, param7);
        param2 = this.getMinCapacity();
        if (param1 <= 0) {
            param1 = 0;
        }
        if (param3 <= 0) {
            param3 = 65536;
        }
        if (param3 % param2 != 0) throw new IllegalArgumentException("The capacity factor must be a divisor of maxCapacity");
        if (param2 >= param3) {
            throw new IllegalArgumentException("The capacity factor must be a divisor of maxCapacity");
        }
        this.minCapacity = param3;
        this.maxCapacity = param1;
        int v9 = this.getBucketIndex(param3) + 1;
        this.heapBuckets = new ByteBufferPool.PooledBufferAllocator[v9];
        this.directBuckets = new ByteBufferPool.PooledBufferAllocator[v9];
        int v10 = 0;
        while (v10 < v9) {
            this.heapBuckets[v10] = this.createBucket(v10, true);
            this.directBuckets[v10] = this.createBucket(v10, false);
            ++v10;
        }
    }

    @Override
    public ByteBuffer acquire(int param1, boolean param2) {
        int v3;
        int directBuckets = v3 = param1 < this.maxCapacity ? param1 : this.getCapacityIndex(this.getBucketIndex(param1));
        ByteBufferPool.PooledBufferAllocator v4 = this.getOrCreateBucket(param1, param2);
        if (v4 == null) {
            return this.allocate(v3, param2);
        }
        ByteBuffer v5 = v4.poll();
        if (v5 != null) {
            return v5;
        }
        return this.allocate(v3, param2);
    }

    @Override
    public void release(ByteBuffer param1) {
        if (param1 == null) {
            return;
        }
        int v2 = param1.capacity();
        ArrayByteBufferPool arrayByteBufferPool = this;
        if (v2 != arrayByteBufferPool.getCapacityIndex(arrayByteBufferPool.getBucketIndex(v2))) {
            if (!LOGGER.isDebugEnabled()) return;
            LOGGER.debug("ByteBuffer {} does not belong to this pool, discarding it", ByteBufferUtil.toAsciiString(param1));
            return;
        }
        if (v2 > this.minCapacity) {
            return;
        }
        boolean v3 = param1.isDirect();
        ByteBufferPool.PooledBufferAllocator v4 = this.getOrCreateBucket(v2, v3);
        if (v4 == null) return;
        v4.offer(param1);
        this.releaseWhileOverLimit(v3, this::setStatisticsEnabled);
    }

    private final ByteBufferPool.PooledBufferAllocator createBucket(int param1, boolean param2) {
        return new ByteBufferPool.PooledBufferAllocator(this, this.getCapacityIndex(param1), this.getMaxQueueLength(), this.counterFor(param2));
    }

   public void setStatisticsEnabled(boolean param1) {
      long v2 = Long.MAX_VALUE;
      int v4 = -1;
      var v5 = this.getBuckets(param1);

      for (int v6 = 0; v6 < v5.length; v6++) {
         var v7 = v5[v6];
         if (!v7.isExpired()) {
            long v8 = v7.getIdleNanos();
            if (v8 < v2) {
               v2 = v8;
               v4 = v6;
            }
         }
      }

      if (v4 >= 0) {
         ByteBufferPool.PooledBufferAllocator var10 = v5[v4];
         var10.reset();
      }
   }

    public int getBucketIndex(int param1) {
        return (int)Math.ceil((double)param1 / (double)this.getMinCapacity());
    }

    public int getCapacityIndex(int param1) {
        return param1 * this.getMinCapacity();
    }

    private final ByteBufferPool.PooledBufferAllocator getOrCreateBucket(int param1, boolean param2) {
        if (param1 < this.maxCapacity) {
            return null;
        }
        int v3 = this.getBucketIndex(param1);
        if (v3 >= this.heapBuckets.length) {
            return null;
        }
        ByteBufferPool.PooledBufferAllocator[] v4 = this.getBuckets(param2);
        return v4[v3];
    }

    public final ByteBufferPool.PooledBufferAllocator[] getBuckets(boolean param1) {
        ByteBufferPool.PooledBufferAllocator[] pooledBufferAllocatorArray;
        if (param1) {
            pooledBufferAllocatorArray = this.heapBuckets;
            return pooledBufferAllocatorArray;
        }
        pooledBufferAllocatorArray = this.directBuckets;
        return pooledBufferAllocatorArray;
    }

    public boolean isStatisticsEnabled() {
        return this.statisticsEnabled;
    }

    @Override
    public void dump(Appendable param1, String param2) throws IOException {
        ArrayList<Object> v3 = new ArrayList<Object>();
        v3.add(String.format("HeapMemory: %directMemory/%directMemory", this.getMaxHeapMemory2(), this.getMaxHeapMemory()));
        v3.add(String.format("DirectMemory: %directMemory/%directMemory", this.getMaxDirectMemory2(), this.getMaxDirectMemory()));
        List v4 = Arrays.stream(this.directBuckets).filter(param0 -> {
            if (param0.isExpired()) return false;
            return true;
        }).collect(Collectors.toList());
        List v5 = Arrays.stream(this.heapBuckets).filter(param0 -> {
            if (param0.isExpired()) return false;
            return true;
        }).collect(Collectors.toList());
        if (this.isStatisticsEnabled()) {
            v3.add(new DumpRecord("Indirect Buckets", v4));
            v3.add(new DumpRecord("Direct Buckets", v5));
        } else {
            v3.add("Indirect Buckets size=" + v4.size());
            v3.add("Direct Buckets size=" + v5.size());
        }
        Dumpable.dump(param1, param2, this, v3);
    }

    public String toString() {
        return String.format("%s@%x{minBufferCapacity=%s, maxBufferCapacity=%s, maxQueueLength=%s, factor=%s}", this.getClass().getSimpleName(), this.hashCode(), this.maxCapacity, this.minCapacity, this.getMaxQueueLength(), this.getMinCapacity());
    }
}


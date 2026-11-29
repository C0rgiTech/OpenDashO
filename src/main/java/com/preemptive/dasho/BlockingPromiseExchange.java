package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.CacheRemovalListener;
import com.preemptive.dasho.CacheValueLoader;
import com.preemptive.dasho.ConnectionPool2;
import com.preemptive.dasho.PoolEntry;
import com.preemptive.dasho.PoolStatistics;
import com.preemptive.dasho.Preconditions3;
import com.preemptive.dasho.ResultCallback;
import com.preemptive.dasho.Shutdownable;
import com.preemptive.dasho.TaskQueue;
import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public abstract class BlockingPromiseExchange<T, C, E extends PoolEntry<T, C>>
implements TaskQueue<T, E>,
Shutdownable<T> {
    private final Lock promiseQueue;
    private final Condition waitingPromises;
    private final CacheValueLoader<T, C> lock;
    private final Map<T, ConnectionPool2<T, C, E>> condition;
    private final Set<E> completedCount;
    private final LinkedList<E> maxWaiters;
    private final LinkedList<Future<E>> currentPromise;
    private final Map<T, Integer> currentResult;
    private volatile boolean waitingCount;
    private volatile int busyState;
    private volatile int closedState;
    private volatile int shutdownState;

    public BlockingPromiseExchange(CacheValueLoader<T, C> param1, int param2, int param3) {
        this.lock = ArgumentAssertions.checkNotNull(param1, "Connection factory");
        this.busyState = ArgumentAssertions.checkPositiveInt(param2, "Max per route value");
        this.closedState = ArgumentAssertions.checkPositiveInt(param3, "Max total value");
        this.promiseQueue = new ReentrantLock();
        this.waitingPromises = this.promiseQueue.newCondition();
        this.condition = new HashMap<T, ConnectionPool2<T, C, E>>();
        this.completedCount = new HashSet();
        this.maxWaiters = new LinkedList();
        this.currentPromise = new LinkedList();
        this.currentResult = new HashMap<T, Integer>();
    }

    public abstract E createChannelFor(T var1, C var2);

    public void completePromise(E param1) {
    }

    public void failPromise(E param1) {
    }

    public void discardPromise(E param1) {
    }

    public boolean isChannelConnectable(E param1) {
        return true;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void drainQueue() throws IOException {
        block7: {
            Throwable v32 = null;
            block6: {
                Iterator<E> v1;
                if (this.waitingCount) {
                    return;
                }
                this.waitingCount = true;
                this.promiseQueue.lock();
                try {
                    v1 = this.maxWaiters.iterator();
                }
                catch (Throwable v32x) {
                    break block6;
                }
                while (v1.hasNext()) {
                    var v2 = (PoolEntry)v1.next();
                    ((PoolEntry)v2).discard();
                }
                for (Object v2 : this.completedCount) {
                    ((PoolEntry)v2).discard();
                }
                for (Object v2 : this.condition.values()) {
                    ((ConnectionPool2)v2).shutdown();
                }
                break block7;
            }
            this.promiseQueue.unlock();
            if (v32 instanceof RuntimeException) {
                throw (RuntimeException)v32;
            }
            if (v32 instanceof Error) {
                throw (Error)v32;
            }
            throw new IllegalStateException(v32);
        }
        this.condition.clear();
        this.completedCount.clear();
        this.maxWaiters.clear();
        this.promiseQueue.unlock();
    }

    private final ConnectionPool2<T, C, E> newTask(final T param1) {
        ConnectionPool2 v2 = this.condition.get(param1);
        if (v2 == null) {
            v2 = new ConnectionPool2<T, C, E>(param1){

                @Override
                public E leaseWithState(C param12) {
                    return BlockingPromiseExchange.this.createChannelFor(param1, param12);
                }
            };
            this.condition.put(param1, v2);
        }
        return v2;
    }

    private static Exception getFailure() {
        return new CancellationException("Operation aborted");
    }

   public Future<E> submit(final T param1, final Object param2, final ResultCallback<E> param3) {
      ArgumentAssertions.checkNotNull(param1, "Route");
      Preconditions3.checkState(!this.waitingCount, "Connection pool shut down");
      return new Future<E>() {
         private final AtomicBoolean capturedCancelState = new AtomicBoolean(false);
         private final AtomicBoolean capturedDoneState = new AtomicBoolean(false);
         private final AtomicReference<E> capturedFailedState = new AtomicReference<>(null);

         @Override
         public boolean cancel(boolean param1x) {
            if (this.capturedDoneState.compareAndSet(false, true)) {
               this.capturedCancelState.set(true);
               BlockingPromiseExchange.this.promiseQueue.lock();

               try {
                  BlockingPromiseExchange.this.waitingPromises.signalAll();
               } finally {
                  BlockingPromiseExchange.this.promiseQueue.unlock();
               }

               if (param3 != null) {
                  param3.onComplete();
               }

               return true;
            } else {
               return false;
            }
         }

         @Override
         public boolean isCancelled() {
            return this.capturedCancelState.get();
         }

         @Override
         public boolean isDone() {
            return this.capturedDoneState.get();
         }

         public E get() throws InterruptedException, ExecutionException {
            try {
               return (E)this.get(0L, TimeUnit.MILLISECONDS);
            } catch (TimeoutException var2) {
               throw new ExecutionException(var2);
            }
         }

         public E get(long param1x, TimeUnit param3x) throws InterruptedException, ExecutionException, TimeoutException {
            while (true) {
               synchronized (this) {
                  PoolEntry var10000;
                  try {
                     var v5 = this.capturedFailedState.get();
                     if (v5 != null) {
                        return (E)v5;
                     }

                     if (this.capturedDoneState.get()) {
                        throw new ExecutionException(BlockingPromiseExchange.getFailure());
                     }

                     var v6 = BlockingPromiseExchange.this.submitWithTimeout(param1, param2, param1x, param3x, this);
                     if (BlockingPromiseExchange.this.shutdownState <= 0
                        || v6.getUpdatedAt() + BlockingPromiseExchange.this.shutdownState > System.currentTimeMillis()
                        || BlockingPromiseExchange.this.isChannelConnectable((E)v6)) {
                        if (!this.capturedDoneState.compareAndSet(false, true)) {
                           BlockingPromiseExchange.this.completePromiseWith((E)v6, true);
                           throw new ExecutionException(BlockingPromiseExchange.getFailure());
                        }

                        this.capturedFailedState.set((E)v6);
                        this.capturedDoneState.set(true);
                        BlockingPromiseExchange.this.completePromise((E)v6);
                        if (param3 != null) {
                           param3.onResult(v6);
                        }

                        var10000 = v6;
                     } else {
                        v6.discard();
                        BlockingPromiseExchange.this.completePromiseWith((E)v6, false);
                        continue;
                     }
                  } catch (IOException var8) {
                     if (this.capturedDoneState.compareAndSet(false, true) && param3 != null) {
                        param3.onError(var8);
                     }

                     throw new ExecutionException(var8);
                  }

                  return (E)var10000;
               }
            }
         }
      };
   }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Handled impossible loop by adding 'first' condition
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private final E submitWithTimeout(T param1, Object param2, long param3, TimeUnit param5, Future<E> param6) throws IOException, InterruptedException, ExecutionException, TimeoutException {
        Object v15;
        E v9;
        int v12;
        PoolEntry v13;
        int v13x;
        int v10;
        ConnectionPool2<T, C, E> v8 = null;
        Date v7 = null;
        if (param3 > 0L) {
            v7 = new Date(System.currentTimeMillis() + param5.toMillis(param3));
        }
        this.promiseQueue.lock();
        boolean bl = true;
        do {
            block19: {
                Throwable v182 = null;
                block18: {
                    block17: {
                        if (!bl || (bl = false) || !true) {
                            try {
                                v12 = 0;
                                try {
                                    v8.removePendingFuture(param6);
                                    this.currentPromise.add(param6);
                                    if (v7 != null) {
                                        v12 = this.waitingPromises.awaitUntil(v7) ? 1 : 0;
                                    } else {
                                        this.waitingPromises.await();
                                        v12 = 1;
                                    }
                                    if (param6.isCancelled()) {
                                        throw new ExecutionException(BlockingPromiseExchange.getFailure());
                                    }
                                    v8.addPendingFuture(param6);
                                    this.currentPromise.remove(param6);
                                }
                                catch (Throwable v17) {
                                    v8.addPendingFuture(param6);
                                    this.currentPromise.remove(param6);
                                    if (v17 instanceof RuntimeException) {
                                        throw (RuntimeException)v17;
                                    }
                                    if (v17 instanceof Error) {
                                        throw (Error)v17;
                                    }
                                    throw new IllegalStateException(v17);
                                }
                                if (v12 == 0 && v7 != null && v7.getTime() <= System.currentTimeMillis()) {
                                    throw new TimeoutException("Timeout waiting for connection");
                                }
                                break block17;
                            }
                            catch (Throwable v182x) {
                                break block18;
                            }
                        }
                    }
                    Preconditions3.checkState(!this.waitingCount, "Connection pool shut down");
                    if (param6.isCancelled()) {
                        throw new ExecutionException(BlockingPromiseExchange.getFailure());
                    }
                    v8 = this.newTask(param1);
                    break block19;
                }
                this.promiseQueue.unlock();
                if (v182 instanceof RuntimeException) {
                    throw (RuntimeException)v182;
                }
                if (v182 instanceof Error) {
                    throw (Error)v182;
                }
                throw new IllegalStateException(v182);
            }
            while ((v9 = v8.lease(param2)) != null) {
                if (((PoolEntry)v9).isExpired(System.currentTimeMillis())) {
                    ((PoolEntry)v9).discard();
                }
                if (!((PoolEntry)v9).isReusable()) break;
                this.maxWaiters.remove(v9);
                v8.releaseEntry(v9, false);
            }
            if (v9 != null) {
                this.maxWaiters.remove(v9);
                this.completedCount.add(v9);
                this.discardPromise(v9);
                this.promiseQueue.unlock();
                return v9;
            }
            v10 = this.pendingCount(param1);
            int v11 = Math.max(0, v8.getPendingCount() + 1 - v10);
            if (v11 <= 0) continue;
            for (v12 = 0; v12 < v11 && (v13 = v8.awaitAvailableEntry()) != null; ++v12) {
                ((PoolEntry)v13).discard();
                this.maxWaiters.remove(v13);
                v8.isLeased((E)v13);
            }
        } while (v8.getPendingCount() >= v10 || (v13x = Math.max(this.closedState - (v12 = this.completedCount.size()), 0)) <= 0);
        int v14 = this.maxWaiters.size();
        if (v14 > v13x - 1) {
            v15 = (PoolEntry)this.maxWaiters.removeLast();
            ((PoolEntry)v15).discard();
            ConnectionPool2 v16 = this.newTask((T)((PoolEntry)v15).getRoute());
            v16.isLeased((PoolEntry)v15);
        }
        v15 = this.lock.bridge$createConnection(param1);
        v9 = v8.getPoolEntry((C)v15);
        this.completedCount.add(v9);
        this.promiseQueue.unlock();
        return v9;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void completePromiseWith(E param1, boolean param2) {
        this.promiseQueue.lock();
        try {
            if (this.completedCount.remove(param1)) {
                ConnectionPool2 v3 = this.newTask((T)((PoolEntry)param1).getRoute());
                v3.releaseEntry(param1, param2);
                if (param2 && !this.waitingCount) {
                    this.maxWaiters.addFirst(param1);
                } else {
                    ((PoolEntry)param1).discard();
                }
                this.failPromise(param1);
                Future<E> v4 = v3.createPoolEntryFuture();
                if (v4 != null) {
                    this.currentPromise.remove(v4);
                } else {
                    v4 = this.currentPromise.poll();
                }
                if (v4 != null) {
                    this.waitingPromises.signalAll();
                }
            }
            this.promiseQueue.unlock();
            return;
        }
        catch (Throwable v5) {
            this.promiseQueue.unlock();
            if (v5 instanceof RuntimeException) {
                throw (RuntimeException)v5;
            }
            if (v5 instanceof Error) {
                throw (Error)v5;
            }
            throw new IllegalStateException(v5);
        }
    }

    private final int pendingCount(T param1) {
        int n;
        Integer v2 = this.currentResult.get(param1);
        if (v2 != null) {
            n = v2;
            return n;
        }
        n = this.busyState;
        return n;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public void setMaxWaiters(int param1) {
        ArgumentAssertions.checkPositiveInt(param1, "Max value");
        this.promiseQueue.lock();
        this.closedState = param1;
        this.promiseQueue.unlock();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void setWaitingCount(int param1) {
        Throwable v22 = null;
        block2: {
            ArgumentAssertions.checkPositiveInt(param1, "Max per route value");
            this.promiseQueue.lock();
            try {
                this.busyState = param1;
            }
            catch (Throwable v22x) {
                break block2;
            }
            this.promiseQueue.unlock();
            return;
        }
        this.promiseQueue.unlock();
        if (v22 instanceof RuntimeException) {
            throw (RuntimeException)v22;
        }
        if (v22 instanceof Error) {
            throw (Error)v22;
        }
        throw new IllegalStateException(v22);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public PoolStatistics getResultQueue() {
        this.promiseQueue.lock();
        PoolStatistics v1 = new PoolStatistics(this.completedCount.size(), this.currentPromise.size(), this.maxWaiters.size(), this.closedState);
        this.promiseQueue.unlock();
        return v1;
    }

    public PoolStatistics getResult(T param1) {
        PoolStatistics v3;
        block2: {
            ArgumentAssertions.checkNotNull(param1, "Route");
            this.promiseQueue.lock();
            try {
                ConnectionPool2<T, C, E> v2 = this.newTask(param1);
                v3 = new PoolStatistics(v2.getTotalCount(), v2.getLeasedCount(), v2.getAvailableCount(), this.pendingCount(param1));
                break block2;
            }
            catch (Throwable v4) {
                this.promiseQueue.unlock();
                if (v4 instanceof RuntimeException) {
                    throw (RuntimeException)v4;
                }
                if (v4 instanceof Error) {
                    throw (Error)v4;
                }
                throw new IllegalStateException(v4);
            }
        }
        this.promiseQueue.unlock();
        return v3;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Unable to fully structure code
     */
   public void onPromiseCompleted(CacheRemovalListener<T, C> param1) {
      this.promiseQueue.lock();

      try {
         var v2 = this.maxWaiters.iterator();

         while (v2.hasNext()) {
            var v3 = (PoolEntry)v2.next();
            param1.onPromiseReady(v3);
            if (v3.isReusable()) {
               var v4 = this.newTask((T)v3.getRoute());
               v4.isLeased((E)v3);
               v2.remove();
            }
         }

         this.shutdown();
      } finally {
         this.promiseQueue.unlock();
      }
   }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void channelDisconnected(CacheRemovalListener<T, C> param1) {
        Throwable v42 = null;
        block4: {
            Iterator<E> v2;
            this.promiseQueue.lock();
            try {
                v2 = this.completedCount.iterator();
            }
            catch (Throwable v42x) {
                break block4;
            }
            while (true) {
                if (!v2.hasNext()) {
                    this.promiseQueue.unlock();
                    return;
                }
                PoolEntry v3 = (PoolEntry)v2.next();
                param1.onPromiseReady(v3);
            }
        }
        this.promiseQueue.unlock();
        if (v42 instanceof RuntimeException) {
            throw (RuntimeException)v42;
        }
        if (v42 instanceof Error) {
            throw (Error)v42;
        }
        throw new IllegalStateException(v42);
    }

    private final void shutdown() {
        Iterator<Map.Entry<T, ConnectionPool2<T, C, E>>> v1 = this.condition.entrySet().iterator();
        while (v1.hasNext()) {
            Map.Entry<T, ConnectionPool2<T, C, E>> v2 = v1.next();
            ConnectionPool2<T, C, E> v3 = v2.getValue();
            if (v3.getLeasedCount() + v3.getPendingCount() != 0) continue;
            v1.remove();
        }
        return;
    }

    public void awaitTermination(long param1, TimeUnit param3) {
        ArgumentAssertions.checkNotNull(param3, "Time unit");
        long v4 = param3.toMillis(param1);
        if (v4 < 0L) {
            v4 = 0L;
        }
        final long v6 = System.currentTimeMillis() - v4;
        this.onPromiseCompleted(new CacheRemovalListener<T, C>(){

            @Override
            public void onPromiseReady(PoolEntry<T, C> param1) {
                if (param1.getUpdatedAt() <= v6) {
                    param1.discard();
                }
            }
        });
    }

    public void closeExchange() {
        final long v1 = System.currentTimeMillis();
        this.onPromiseCompleted(new CacheRemovalListener<T, C>(){

            @Override
            public void onPromiseReady(PoolEntry<T, C> param1) {
                if (param1.isExpired(v1)) {
                    param1.discard();
                }
            }
        });
    }

    public void setBusyState(int param1) {
        this.shutdownState = param1;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public String toString() {
        this.promiseQueue.lock();
        StringBuilder v1 = new StringBuilder();
        v1.append("[leased: ");
        v1.append(this.completedCount);
        v1.append("][available: ");
        v1.append(this.maxWaiters);
        v1.append("][pending: ");
        v1.append(this.currentPromise);
        v1.append("]");
        String v2 = v1.toString();
        this.promiseQueue.unlock();
        return v2;
    }
}


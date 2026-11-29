package com.preemptive.dasho.support.http;

import com.preemptive.dasho.app.ArgumentAssertions;
import com.preemptive.dasho.bytecode.constantpool.PoolEntry;
import com.preemptive.dasho.support.validation.Preconditions3;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Set;
import java.util.concurrent.Future;

public abstract class ConnectionPool2<T, C, E extends PoolEntry<T, C>> {
    private final T poolKey;
    private final Set<E> leasedEntries;
    private final LinkedList<E> availableEntries;
    private final LinkedList<Future<E>> pendingFutures;

    public ConnectionPool2(T param1) {
        this.poolKey = param1;
        this.leasedEntries = new HashSet();
        this.availableEntries = new LinkedList();
        this.pendingFutures = new LinkedList();
    }

    public abstract E leaseWithState(C var1);

    public int getTotalCount() {
        return this.leasedEntries.size();
    }

    public int getLeasedCount() {
        return this.pendingFutures.size();
    }

    public int getAvailableCount() {
        return this.availableEntries.size();
    }

    public int getPendingCount() {
        return this.availableEntries.size() + this.leasedEntries.size();
    }

    public E lease(Object param1) {
        if (!this.availableEntries.isEmpty()) {
            E v3;
            Iterator v2;
            if (param1 != null) {
                v2 = this.availableEntries.iterator();
                while (v2.hasNext()) {
                    v3 = (E)(PoolEntry)v2.next();
                    if (!param1.equals(v3.getState())) continue;
                    v2.remove();
                    this.leasedEntries.add(v3);
                    return (E)v3;
                }
            }
            v2 = this.availableEntries.iterator();
            while (v2.hasNext()) {
                v3 = (E)(PoolEntry)v2.next();
                if (v3.getState() != null) continue;
                v2.remove();
                this.leasedEntries.add(v3);
                return (E)v3;
            }
        }
        return null;
    }

    public E awaitAvailableEntry() {
        PoolEntry poolEntry;
        if (this.availableEntries.isEmpty()) {
            poolEntry = null;
            return (E)poolEntry;
        }
        poolEntry = (PoolEntry)this.availableEntries.getLast();
        return (E)poolEntry;
    }

    public boolean isLeased(E param1) {
        ArgumentAssertions.checkNotNull(param1, "Pool entry");
        return this.availableEntries.remove(param1) || this.leasedEntries.remove(param1);
    }

    public void releaseEntry(E param1, boolean param2) {
        ArgumentAssertions.checkNotNull(param1, "Pool entry");
        boolean v3 = this.leasedEntries.remove(param1);
        Preconditions3.checkState(v3, "Entry %s has not been leased from this pool", param1);
        if (param2) {
            this.availableEntries.addFirst(param1);
        }
    }

    public E getPoolEntry(C param1) {
        E v2 = this.leaseWithState(param1);
        this.leasedEntries.add(v2);
        return v2;
    }

    public void removePendingFuture(Future<E> param1) {
        if (param1 == null) {
            return;
        }
        this.pendingFutures.add(param1);
    }

    public Future<E> createPoolEntryFuture() {
        return this.pendingFutures.poll();
    }

    public void addPendingFuture(Future<E> param1) {
        if (param1 == null) {
            return;
        }
        this.pendingFutures.remove(param1);
    }

    public void shutdown() {
        for (Future v2 : this.pendingFutures) {
            v2.cancel(true);
        }
        this.pendingFutures.clear();
        for (Object v2 : this.availableEntries) {
            ((PoolEntry)v2).discard();
        }
        this.availableEntries.clear();
        Iterator v1 = this.leasedEntries.iterator();
        while (true) {
            Object v2;
            if (!v1.hasNext()) {
                this.leasedEntries.clear();
                return;
            }
            v2 = (PoolEntry)v1.next();
            ((PoolEntry)v2).discard();
        }
    }

    public String toString() {
        StringBuilder v1 = new StringBuilder();
        v1.append("[route: ");
        v1.append(this.poolKey);
        v1.append("][leased: ");
        v1.append(this.leasedEntries.size());
        v1.append("][available: ");
        v1.append(this.availableEntries.size());
        v1.append("][pending: ");
        v1.append(this.pendingFutures.size());
        v1.append("]");
        return v1.toString();
    }
}

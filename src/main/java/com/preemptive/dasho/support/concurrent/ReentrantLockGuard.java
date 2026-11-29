package com.preemptive.dasho.support.concurrent;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class ReentrantLockGuard {
    private final ReentrantLock lock = new ReentrantLock();
    private final LockHandle handle = new LockHandle();

    public LockHandle acquire() {
        this.lock.lock();
        return this.handle;
    }

    public boolean isLocked() {
        return this.lock.isLocked();
    }

    public Condition newCondition() {
        return this.lock.newCondition();
    }

    public class LockHandle
    implements AutoCloseable {
        @Override
        public void close() {
            ReentrantLockGuard.this.lock.unlock();
        }
    }

    public static ReentrantLock accessLock(ReentrantLockGuard inst) {
        return inst.lock;
    }
}

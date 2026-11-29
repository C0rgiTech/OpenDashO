package com.preemptive.dasho.bytecode.constantpool;

import com.preemptive.dasho.app.ArgumentAssertions;
import java.util.concurrent.TimeUnit;

public abstract class PoolEntry<T, C> {
    private final String stringField;
    private final T route;
    private final C connection;
    private final long createdAt;
    private final long validUntil;
    private long updatedAt;
    private long expiryAt;
    private volatile Object state;

    public PoolEntry(String param1, T param2, C param3, long param4, TimeUnit param6) {
        long v7;
        ArgumentAssertions.checkNotNull(param2, "Route");
        ArgumentAssertions.checkNotNull(param3, "Connection");
        ArgumentAssertions.checkNotNull(param6, "Time unit");
        this.stringField = param1;
        this.route = param2;
        this.connection = param3;
        this.updatedAt = this.createdAt = System.currentTimeMillis();
        this.validUntil = param4 > 0L ? ((v7 = this.createdAt + param6.toMillis(param4)) > 0L ? v7 : Long.MAX_VALUE) : Long.MAX_VALUE;
        this.expiryAt = this.validUntil;
    }

    public String getId() {
        return this.stringField;
    }

    public T getRoute() {
        return this.route;
    }

    public C getConnection() {
        return this.connection;
    }

    public Object getState() {
        return this.state;
    }

    public void setState(Object param1) {
        this.state = param1;
    }

    public synchronized long getUpdatedAt() {
        return this.updatedAt;
    }

    public synchronized long getExpiryAt() {
        return this.expiryAt;
    }

    public synchronized void updateExpiry(long param1, TimeUnit param3) {
        ArgumentAssertions.checkNotNull(param3, "Time unit");
        this.updatedAt = System.currentTimeMillis();
        long v4 = param1 > 0L ? this.updatedAt + param3.toMillis(param1) : Long.MAX_VALUE;
        this.expiryAt = Math.min(v4, this.validUntil);
    }

    public synchronized boolean isExpired(long param1) {
        return param1 >= this.expiryAt;
    }

    public abstract void discard();

    public abstract boolean isReusable();

    public String toString() {
        StringBuilder v1 = new StringBuilder();
        v1.append("[id:");
        v1.append(this.stringField);
        v1.append("][route:");
        v1.append(this.route);
        v1.append("][state:");
        v1.append(this.state);
        v1.append("]");
        return v1.toString();
    }
}

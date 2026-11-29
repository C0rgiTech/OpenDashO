package com.preemptive.dasho.support.logging;

import java.util.concurrent.atomic.AtomicLong;

public class PackedIntCounter
extends AtomicLong {
    public PackedIntCounter() {
    }

    public PackedIntCounter(int param1, int param2) {
        super(PackedIntCounter.pack(param1, param2));
    }

    public int getHigh() {
        return PackedIntCounter.highOf(this.get());
    }

    public int getLow() {
        return PackedIntCounter.lowOf(this.get());
    }

    public int getAndSetHigh(int param1) {
        long v4;
        long v2;
        while (!this.compareAndSet(v2 = this.get(), v4 = PackedIntCounter.withHigh(v2, param1))) {
        }
        return PackedIntCounter.highOf(v2);
    }

    public int getAndSetLow(int param1) {
        long v4;
        long v2;
        while (!this.compareAndSet(v2 = this.get(), v4 = PackedIntCounter.withLow(v2, param1))) {
        }
        return PackedIntCounter.lowOf(v2);
    }

    public void setValue(int param1, int param2) {
        this.set(PackedIntCounter.pack(param1, param2));
    }

    public boolean compareAndSetHigh(int param1, int param2) {
        long v5;
        long v3;
        do {
            if (PackedIntCounter.lowOf(v3 = this.get()) == param1) continue;
            return false;
        } while (!this.compareAndSet(v3, v5 = PackedIntCounter.withLow(v3, param2)));
        return true;
    }

    public boolean compareAndSetValue(long param1, int param3, int param4) {
        long v5 = PackedIntCounter.pack(param3, param4);
        return this.compareAndSet(param1, v5);
    }

    public void add(int param1, int param2) {
        long v5;
        long v3;
        while (!this.compareAndSet(v3 = this.get(), v5 = PackedIntCounter.pack(PackedIntCounter.highOf(v3) + param1, PackedIntCounter.lowOf(v3) + param2))) {
        }
    }

    public static int highOf(long param0) {
        return (int)(param0 >> 32 & 0xFFFFFFFFL);
    }

    public static int lowOf(long param0) {
        return (int)(param0 & 0xFFFFFFFFL);
    }

    public static long pack(int param0, int param1) {
        long v2 = (long)param0 & 0xFFFFFFFFL;
        long v4 = (long)param1 & 0xFFFFFFFFL;
        return (v2 << 32) + v4;
    }

    public static long withHigh(long param0, int param2) {
        long v3 = (long)param2 & 0xFFFFFFFFL;
        long v5 = param0 & 0xFFFFFFFFL;
        return (v3 << 32) + v5;
    }

    public static long withLow(long param0, int param2) {
        long v3 = param0 >> 32 & 0xFFFFFFFFL;
        long v5 = (long)param2 & 0xFFFFFFFFL;
        return (v3 << 32) + v5;
    }
}

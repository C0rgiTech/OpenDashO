package com.preemptive.dasho.support.collections;

public final class IdGenerator {
    private int counter;

    public IdGenerator(int param1) {
        this.counter = param1;
    }

    public int nextId() {
        return this.counter++;
    }
}

package com.preemptive.dasho;

public final class IdGenerator {
    private int counter;

    public IdGenerator(int param1) {
        this.counter = param1;
    }

    public int nextId() {
        return this.counter++;
    }
}


package com.preemptive.dasho.support.logging;

public class BoundsCounter {
    private final int lowerBound;
    private final int upperBound;
    private int current;

    public BoundsCounter(int param1, int param2) {
        if (param1 < 0) {
            throw new IndexOutOfBoundsException("Lower bound cannot be negative");
        }
        if (param1 <= param2) {
            this.lowerBound = param1;
            this.upperBound = param2;
            this.current = param1;
            return;
        }
        throw new IndexOutOfBoundsException("Lower bound cannot be greater then upper bound");
    }

    public int getUpperBound() {
        return this.upperBound;
    }

    public int getLowerBound() {
        return this.current;
    }

    public void setCurrent(int param1) {
        if (param1 < this.lowerBound) {
            throw new IndexOutOfBoundsException("pos: " + param1 + " < lowerBound: " + this.lowerBound);
        }
        if (param1 > this.upperBound) {
            throw new IndexOutOfBoundsException("pos: " + param1 + " > upperBound: " + this.upperBound);
        }
        this.current = param1;
    }

    public boolean hasNext() {
        if (this.current < this.upperBound) return false;
        return true;
    }

    public String toString() {
        StringBuilder v1 = new StringBuilder();
        v1.append('[');
        v1.append(Integer.toString(this.lowerBound));
        v1.append('>');
        v1.append(Integer.toString(this.current));
        v1.append('>');
        v1.append(Integer.toString(this.upperBound));
        v1.append(']');
        return v1.toString();
    }
}

package com.preemptive.dasho;

import com.preemptive.dasho.SegmentedByteArrayOutputStream;

public class FastByteArrayOutputStream
extends SegmentedByteArrayOutputStream {
    public FastByteArrayOutputStream() {
        this(1024);
    }

    public FastByteArrayOutputStream(int param1) {
        if (param1 < 0) {
            throw new IllegalArgumentException("Negative initial size: " + param1);
        }
        FastByteArrayOutputStream v2 = this;
        synchronized (v2) {
            this.expand(param1);
            return;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void write(byte[] param1, int param2, int param3) {
        if (param2 < 0) throw new IndexOutOfBoundsException();
        if (param2 > param1.length) throw new IndexOutOfBoundsException();
        if (param3 < 0) throw new IndexOutOfBoundsException();
        if (param2 + param3 > param1.length) throw new IndexOutOfBoundsException();
        if (param2 + param3 >= 0) {
            if (param3 == 0) {
                return;
            }
            FastByteArrayOutputStream v4 = this;
            synchronized (v4) {
                this.writeToSegments(param1, param2, param3);
                return;
            }
        }
        throw new IndexOutOfBoundsException();
    }

    @Override
    public synchronized void write(int param1) {
        this.writeByte(param1);
    }

    @Override
    public synchronized byte[] toByteArray() {
        return this.copyBytes();
    }
}


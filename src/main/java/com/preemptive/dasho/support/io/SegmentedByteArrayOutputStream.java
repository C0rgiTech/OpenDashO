package com.preemptive.dasho.support.io;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public abstract class SegmentedByteArrayOutputStream
extends OutputStream {
    private static final byte[] EMPTY_BUFFER = new byte[0];
    private final List<byte[]> segments = new ArrayList<byte[]>();
    private int segmentIndex;
    private int segmentStart;
    private byte[] currentSegment;
    public int count;
    private boolean closed = true;

    public void expand(int param1) {
        int v2;
        if (this.segmentIndex < this.segments.size() - 1) {
            this.segmentStart += this.currentSegment.length;
            ++this.segmentIndex;
            this.currentSegment = this.segments.get(this.segmentIndex);
            return;
        }
        if (this.currentSegment == null) {
            v2 = param1;
            this.segmentStart = 0;
        } else {
            v2 = Math.max(this.currentSegment.length << 1, param1 - this.segmentStart);
            this.segmentStart += this.currentSegment.length;
        }
        ++this.segmentIndex;
        this.currentSegment = new byte[v2];
        this.segments.add(this.currentSegment);
    }

    @Override
    public abstract void write(byte[] var1, int var2, int var3);

    public void writeToSegments(byte[] param1, int param2, int param3) {
        int v4 = this.count + param3;
        int v5 = param3;
        int v6 = this.count - this.segmentStart;
        while (v5 > 0) {
            int v7 = Math.min(v5, this.currentSegment.length - v6);
            System.arraycopy(param1, param2 + param3 - v5, this.currentSegment, v6, v7);
            if ((v5 -= v7) <= 0) continue;
            this.expand(v4);
            v6 = 0;
        }
        this.count = v4;
    }

    @Override
    public abstract void write(int var1);

    public void writeByte(int param1) {
        int v2 = this.count - this.segmentStart;
        if (v2 == this.currentSegment.length) {
            this.expand(this.count + 1);
            v2 = 0;
        }
        this.currentSegment[v2] = (byte)param1;
        ++this.count;
    }

    @Override
    public void close() throws IOException {
    }

    public abstract byte[] toByteArray();

    public byte[] copyBytes() {
        int v6;
        int v1 = this.count;
        if (v1 == 0) {
            return EMPTY_BUFFER;
        }
        byte[] v2 = new byte[v1];
        int v3 = 0;
        Iterator<byte[]> v4 = this.segments.iterator();
        do {
            if (!v4.hasNext()) return v2;
            byte[] v5 = v4.next();
            v6 = Math.min(v5.length, v1);
            System.arraycopy(v5, 0, v2, v3, v6);
            v3 += v6;
        } while ((v1 -= v6) != 0);
        return v2;
    }

    @Deprecated
    public String toString() {
        return new String(this.toByteArray(), Charset.defaultCharset());
    }
}

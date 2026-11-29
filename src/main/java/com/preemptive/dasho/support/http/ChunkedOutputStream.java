package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.collections.Lists;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.io.OutputStreamFactory;
import com.preemptive.dasho.support.io.RelayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

public class ChunkedOutputStream
extends RelayOutputStream {
    private final List<byte[]> chunks = Lists.newArrayList();
    private byte[] buffer;
    private int position;

    public ChunkedOutputStream() {
        this(16384);
    }

    public ChunkedOutputStream(int param1) {
        this.buffer = new byte[param1];
    }

    @Override
    public void writeTo(OutputStream param1) throws IOException {
        for (byte[] v3 : this.chunks) {
            param1.write(v3);
        }
        if (this.position > 0) {
            param1.write(this.buffer, 0, this.position);
        }
        this.chunks.clear();
        this.position = 0;
    }

    @Override
    public void write(int param1) throws IOException {
        if (this.remainingCapacity() == 0) {
            this.chunks.add(this.buffer);
            this.buffer = new byte[this.buffer.length];
            this.position = 0;
        }
        this.buffer[this.position++] = (byte)param1;
    }

    @Override
    public void write(byte[] param1) throws IOException {
        this.write(param1, 0, param1.length);
    }

    @Override
    public void write(byte[] param1, int param2, int param3) throws IOException {
        int v4 = this.remainingCapacity();
        int v5 = 0;
        while (param3 - v5 > 0) {
            int v6 = Math.min(v4, param3 - v5);
            System.arraycopy(param1, param2 + v5, this.buffer, this.position, v6);
            v5 += v6;
            this.position += v6;
            v4 = this.remainingCapacity();
            if (v4 != 0) continue;
            this.chunks.add(this.buffer);
            this.buffer = new byte[this.buffer.length];
            this.position = 0;
            v4 = this.buffer.length;
        }
        return;
    }

    private final int remainingCapacity() {
        return this.buffer.length - this.position;
    }

    @NonNull
    public static OutputStreamFactory newFactory() {
        return ChunkedOutputStream.newFactory(16384);
    }

    @NonNull
    public static OutputStreamFactory newFactory(final int param0) {
        return new OutputStreamFactory(){

            @Override
            public RelayOutputStream createOutputStream() {
                return new ChunkedOutputStream(param0);
            }
        };
    }
}

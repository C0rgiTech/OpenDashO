package com.preemptive.dasho;

import com.preemptive.dasho.InputStreamDecorator;
import java.io.IOException;
import java.io.InputStream;

public class DecodingInputStream
extends InputStream {
    private final InputStream source;
    private final InputStreamDecorator decoder;
    private InputStream decodedStream;

    public DecodingInputStream(InputStream param1, InputStreamDecorator param2) {
        this.source = param1;
        this.decoder = param2;
    }

    private final void initializeDecoder() throws IOException {
        if (this.decodedStream == null) {
            this.decodedStream = this.decoder.decorate(this.source);
        }
    }

    @Override
    public int read() throws IOException {
        this.initializeDecoder();
        return this.decodedStream.read();
    }

    @Override
    public int read(byte[] param1) throws IOException {
        this.initializeDecoder();
        return this.decodedStream.read(param1);
    }

    @Override
    public int read(byte[] param1, int param2, int param3) throws IOException {
        this.initializeDecoder();
        return this.decodedStream.read(param1, param2, param3);
    }

    @Override
    public long skip(long param1) throws IOException {
        this.initializeDecoder();
        return this.decodedStream.skip(param1);
    }

    @Override
    public boolean markSupported() {
        return false;
    }

    @Override
    public int available() throws IOException {
        this.initializeDecoder();
        return this.decodedStream.available();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void close() throws IOException {
        Throwable v12;
        block3: {
            block2: {
                try {
                    if (this.decodedStream == null) break block2;
                    this.decodedStream.close();
                }
                catch (Throwable v13) {
                    break block3;
                }
            }
            this.source.close();
            return;
        }
        this.source.close();
        throw new java.io.IOException();
    }
}


package com.preemptive.dasho.support.io;

import com.preemptive.dasho.support.http.Wire;
import java.io.IOException;
import java.io.InputStream;

public class InstrumentedInputStream
extends InputStream {
    private final InputStream input;
    private final Wire readBuffer;

    public InstrumentedInputStream(InputStream param1, Wire param2) {
        this.input = param1;
        this.readBuffer = param2;
    }

    @Override
    public int read() throws IOException {
        try {
            int v1 = this.input.read();
            if (v1 != -1) {
                this.readBuffer.inputByte(v1);
            } else {
                this.readBuffer.inputString("end of stream");
            }
            return v1;
        }
        catch (IOException v1) {
            this.readBuffer.inputString("[read] I/O error: " + v1.getMessage());
            throw v1;
        }
    }

    @Override
    public int read(byte[] param1) throws IOException {
        try {
            int v2 = this.input.read(param1);
            if (v2 == -1) {
                this.readBuffer.inputString("end of stream");
                return v2;
            }
            if (v2 <= 0) return v2;
            this.readBuffer.input(param1, 0, v2);
            return v2;
        }
        catch (IOException v2) {
            this.readBuffer.inputString("[read] I/O error: " + v2.getMessage());
            throw v2;
        }
    }

    @Override
    public int read(byte[] param1, int param2, int param3) throws IOException {
        try {
            int v4 = this.input.read(param1, param2, param3);
            if (v4 != -1) {
                if (v4 <= 0) return v4;
                this.readBuffer.input(param1, param2, v4);
                return v4;
            }
            this.readBuffer.inputString("end of stream");
            return v4;
        }
        catch (IOException v4) {
            this.readBuffer.inputString("[read] I/O error: " + v4.getMessage());
            throw v4;
        }
    }

    @Override
    public long skip(long param1) throws IOException {
        try {
            return super.skip(param1);
        }
        catch (IOException v3) {
            this.readBuffer.inputString("[skip] I/O error: " + v3.getMessage());
            throw v3;
        }
    }

    @Override
    public int available() throws IOException {
        try {
            return this.input.available();
        }
        catch (IOException v1) {
            this.readBuffer.inputString("[available] I/O error : " + v1.getMessage());
            throw v1;
        }
    }

    @Override
    public void mark(int param1) {
        super.mark(param1);
    }

    @Override
    public void reset() throws IOException {
        super.reset();
    }

    @Override
    public boolean markSupported() {
        return false;
    }

    @Override
    public void close() throws IOException {
        try {
            this.input.close();
            return;
        }
        catch (IOException v1) {
            this.readBuffer.inputString("[close] I/O error: " + v1.getMessage());
            throw v1;
        }
    }
}

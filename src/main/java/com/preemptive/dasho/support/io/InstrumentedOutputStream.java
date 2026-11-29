package com.preemptive.dasho.support.io;

import com.preemptive.dasho.support.http.Wire;
import java.io.IOException;
import java.io.OutputStream;

public class InstrumentedOutputStream
extends OutputStream {
    private final OutputStream output;
    private final Wire writeBuffer;

    public InstrumentedOutputStream(OutputStream param1, Wire param2) {
        this.output = param1;
        this.writeBuffer = param2;
    }

    @Override
    public void write(int param1) throws IOException {
        try {
            this.writeBuffer.outputByte(param1);
            return;
        }
        catch (IOException v2) {
            this.writeBuffer.outputString("[write] I/O error: " + v2.getMessage());
            throw v2;
        }
    }

    @Override
    public void write(byte[] param1) throws IOException {
        try {
            this.writeBuffer.outputBytes(param1);
            this.output.write(param1);
            return;
        }
        catch (IOException v2) {
            this.writeBuffer.outputString("[write] I/O error: " + v2.getMessage());
            throw v2;
        }
    }

    @Override
    public void write(byte[] param1, int param2, int param3) throws IOException {
        try {
            this.writeBuffer.output(param1, param2, param3);
            this.output.write(param1, param2, param3);
            return;
        }
        catch (IOException v4) {
            this.writeBuffer.outputString("[write] I/O error: " + v4.getMessage());
            throw v4;
        }
    }

    @Override
    public void flush() throws IOException {
        try {
            this.output.flush();
        }
        catch (IOException v1) {
            this.writeBuffer.outputString("[flush] I/O error: " + v1.getMessage());
            throw v1;
        }
    }

    @Override
    public void close() throws IOException {
        try {
            this.output.close();
            return;
        }
        catch (IOException v1) {
            this.writeBuffer.outputString("[close] I/O error: " + v1.getMessage());
            throw v1;
        }
    }
}

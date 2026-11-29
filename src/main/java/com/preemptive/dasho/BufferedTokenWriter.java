package com.preemptive.dasho;

import com.preemptive.dasho.AsyncOperationListener;
import com.preemptive.dasho.ExposedByteArrayOutputStream;
import com.preemptive.dasho.HttpOutput;
import java.io.IOException;
import java.io.Writer;

public abstract class BufferedTokenWriter
extends Writer {
    public final HttpOutput outputStream;
    public final ExposedByteArrayOutputStream tokenFormatter;
    public final char[] charBuffer;

    public BufferedTokenWriter(HttpOutput param1) {
        this.outputStream = param1;
        this.charBuffer = new char[512];
        this.tokenFormatter = new ExposedByteArrayOutputStream(512);
    }

    @Override
    public void close() throws IOException {
        this.outputStream.close();
    }

    public void writeToken(AsyncOperationListener param1) {
        this.outputStream.error(param1);
    }

    @Override
    public void flush() throws IOException {
        this.outputStream.flush();
    }

    @Override
    public void write(String param1, int param2, int param3) throws IOException {
        while (param3 > 512) {
            this.write(param1, param2, 512);
            param2 += 512;
            param3 += -512;
        }
        param1.getChars(param2, param2 + param3, this.charBuffer, 0);
        this.write(this.charBuffer, 0, param3);
    }

    @Override
    public void write(char[] param1, int param2, int param3) throws IOException {
        throw new AbstractMethodError();
    }
}


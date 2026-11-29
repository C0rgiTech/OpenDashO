package com.preemptive.dasho.support.io;

import com.preemptive.dasho.annotations.NonNull;
import java.io.IOException;
import java.io.OutputStream;
import java.io.RandomAccessFile;

public class RandomAccessFileOutputStream
extends OutputStream {
    private int position;
    @NonNull
    private final RandomAccessFile file;

    public RandomAccessFileOutputStream(@NonNull RandomAccessFile param1, int param2) {
        this.position = param2;
        this.file = param1;
    }

    @Override
    public void write(int param1) throws IOException {
        this.file.seek(this.position);
        ++this.position;
        this.file.write(param1);
    }

    @Override
    public void write(byte[] param1) throws IOException {
        this.file.seek(this.position);
        this.position += param1.length;
        this.file.write(param1);
    }

    @Override
    public void write(byte[] param1, int param2, int param3) throws IOException {
        this.file.seek(this.position);
        this.position += param3;
        this.file.write(param1, param2, param3);
    }
}

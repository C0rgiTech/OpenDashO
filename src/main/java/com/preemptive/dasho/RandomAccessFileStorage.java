package com.preemptive.dasho;

import com.preemptive.dasho.ContentLengthInputStream;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.RandomAccessDataStore;
import com.preemptive.dasho.RandomAccessFileOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;

public class RandomAccessFileStorage
implements RandomAccessDataStore {
    private final RandomAccessFile file;

    public RandomAccessFileStorage(@NonNull File param1) throws FileNotFoundException, IOException {
        this.file = new RandomAccessFile(param1, "rw");
        this.file.setLength(0L);
    }

    @Override
    @NonNull
    public OutputStream openOutputStream(int param1) {
        return new RandomAccessFileOutputStream(this.file, param1);
    }

    @Override
    @NonNull
    public InputStream openInputStream(int param1) {
        return new ContentLengthInputStream(this.file, param1);
    }

    @Override
    public void close() throws IOException {
        this.file.close();
    }
}


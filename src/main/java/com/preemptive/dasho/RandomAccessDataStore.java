package com.preemptive.dasho;

import com.preemptive.dasho.NonNull;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public interface RandomAccessDataStore {
    @NonNull
    public OutputStream openOutputStream(int var1);

    @NonNull
    public InputStream openInputStream(int var1);

    public void close() throws IOException;
}


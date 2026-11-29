package com.preemptive.dasho.support.collections;

import java.io.Closeable;
import java.io.IOException;
import java.io.OutputStream;

public interface ByteRangeCopier
extends Closeable {
    public void writeRangeTo(OutputStream var1, long var2, long var4) throws IOException;
}

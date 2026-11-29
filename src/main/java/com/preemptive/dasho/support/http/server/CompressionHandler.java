package com.preemptive.dasho.support.http.server;

import java.util.zip.Deflater;

public interface CompressionHandler {
    public Deflater acquireDeflater(Request var1, long var2);

    public boolean isCompressibleMimeType(String var1);

    public void releaseDeflater(Deflater var1);
}

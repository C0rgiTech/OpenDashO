package com.preemptive.dasho.support.http;

import java.io.IOException;
import java.io.InputStream;

public interface EofSensorWatcher {
    public boolean releaseAfterRead(InputStream var1) throws IOException;

    public boolean releaseToleratingSocketError(InputStream var1) throws IOException;

    public boolean streamAbort(InputStream var1) throws IOException;
}

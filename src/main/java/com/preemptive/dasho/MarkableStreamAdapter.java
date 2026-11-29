package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.EofSensorWatcher;
import com.preemptive.dasho.ReadableSource;
import java.io.IOException;
import java.io.InputStream;

public class MarkableStreamAdapter
extends InputStream
implements ReadableSource {
    public InputStream closeShield;
    private boolean markLimit;
    private final EofSensorWatcher delegateStream;

    public MarkableStreamAdapter(InputStream param1, EofSensorWatcher param2) {
        ArgumentAssertions.checkNotNull(param1, "Wrapped stream");
        this.closeShield = param1;
        this.markLimit = false;
        this.delegateStream = param2;
    }

    public boolean canRead() throws IOException {
        if (this.markLimit) {
            throw new IOException("Attempted read on closed stream.");
        }
        return this.closeShield != null;
    }

    @Override
    public int read() throws IOException {
        int v1 = -1;
        if (!this.canRead()) return v1;
        try {
            v1 = this.closeShield.read();
            this.setMarkLimit(v1);
        }
        catch (IOException v2) {
            this.resetStream();
            throw v2;
        }
        return v1;
    }

    @Override
    public int read(byte[] param1, int param2, int param3) throws IOException {
        int v4 = -1;
        if (!this.canRead()) return v4;
        try {
            v4 = this.closeShield.read(param1, param2, param3);
            this.setMarkLimit(v4);
            return v4;
        }
        catch (IOException v5) {
            this.resetStream();
            throw v5;
        }
    }

    @Override
    public int read(byte[] param1) throws IOException {
        return this.read(param1, 0, param1.length);
    }

    @Override
    public int available() throws IOException {
        int v1 = 0;
        if (!this.canRead()) return v1;
        try {
            return this.closeShield.available();
        }
        catch (IOException v2) {
            this.resetStream();
            throw v2;
        }
    }

    @Override
    public void close() throws IOException {
        this.markLimit = true;
        this.markStream();
    }

    public void setMarkLimit(int param1) throws IOException {
        InputStream v2 = this.closeShield;
        if (v2 == null) return;
        if (param1 >= 0) return;
        try {
            boolean v3 = true;
            if (this.delegateStream != null) {
                v3 = this.delegateStream.releaseAfterRead(v2);
            }
            if (!v3) return;
            v2.close();
            return;
        }
        finally {
            this.closeShield = null;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void markStream() throws IOException {
        Throwable v32;
        block5: {
            InputStream v1 = this.closeShield;
            if (v1 != null) {
                block4: {
                    try {
                        boolean v2 = true;
                        if (this.delegateStream != null) {
                            v2 = this.delegateStream.releaseToleratingSocketError(v1);
                        }
                        if (!v2) break block4;
                        v1.close();
                    }
                    catch (Throwable v34) {
                        break block5;
                    }
                }
                this.closeShield = null;
            }
            return;
        }
        this.closeShield = null;
        throw new java.io.IOException();
    }

    public void resetStream() throws IOException {
        Throwable v32;
        block5: {
            InputStream v1 = this.closeShield;
            if (v1 != null) {
                block4: {
                    try {
                        boolean v2 = true;
                        if (this.delegateStream != null) {
                            v2 = this.delegateStream.streamAbort(v1);
                        }
                        if (!v2) break block4;
                        v1.close();
                    }
                    catch (Throwable v34) {
                        break block5;
                    }
                }
                this.closeShield = null;
            }
            return;
        }
        this.closeShield = null;
        throw new java.io.IOException();
    }
}


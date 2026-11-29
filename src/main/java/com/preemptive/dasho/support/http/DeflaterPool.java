package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.http.server.BoundedObjectQueue;
import java.util.zip.Deflater;

public class DeflaterPool
extends BoundedObjectQueue<Deflater> {
    private final int compressionLevel;
    private final boolean nowrap;

    public DeflaterPool(int param1, int param2, boolean param3) {
        super(param1);
        this.compressionLevel = param2;
        this.nowrap = param3;
    }

    @Override
    public Deflater createInstance() {
        return new Deflater(this.compressionLevel, this.nowrap);
    }

    @Override
    public void destroy(Deflater param1) {
        param1.end();
    }

    @Override
    public void reset(Deflater param1) {
        param1.reset();
    }
}

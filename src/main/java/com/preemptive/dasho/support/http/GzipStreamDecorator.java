package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.io.InputStreamDecorator;
import java.io.IOException;
import java.io.InputStream;
import java.util.zip.GZIPInputStream;

public class GzipStreamDecorator
implements InputStreamDecorator {
    private static final GzipStreamDecorator INSTANCE = new GzipStreamDecorator();

    public static GzipStreamDecorator getInstance() {
        return INSTANCE;
    }

    @Override
    public InputStream decorate(InputStream param1) throws IOException {
        return new GZIPInputStream(param1);
    }
}

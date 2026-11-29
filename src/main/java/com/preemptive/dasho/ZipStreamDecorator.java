package com.preemptive.dasho;

import com.preemptive.dasho.GzipInputStream;
import com.preemptive.dasho.InputStreamDecorator;
import java.io.IOException;
import java.io.InputStream;

public class ZipStreamDecorator
implements InputStreamDecorator {
    private static final ZipStreamDecorator INSTANCE = new ZipStreamDecorator();

    public static ZipStreamDecorator getInstance() {
        return INSTANCE;
    }

    @Override
    public InputStream decorate(InputStream param1) throws IOException {
        return new GzipInputStream(param1);
    }
}


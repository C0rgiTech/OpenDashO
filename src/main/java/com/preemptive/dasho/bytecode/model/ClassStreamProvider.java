package com.preemptive.dasho.bytecode.model;

import java.io.IOException;
import java.io.InputStream;

public interface ClassStreamProvider {
    public InputStream openStream(ClassName var1) throws IOException;
}

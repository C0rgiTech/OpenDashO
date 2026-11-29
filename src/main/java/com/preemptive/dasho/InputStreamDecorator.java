package com.preemptive.dasho;

import java.io.IOException;
import java.io.InputStream;

public interface InputStreamDecorator {
    public InputStream decorate(InputStream var1) throws IOException;
}


package com.preemptive.dasho.support.io;

import java.io.IOException;
import java.io.InputStream;

public interface InputStreamDecorator {
    public InputStream decorate(InputStream var1) throws IOException;
}

package com.preemptive.dasho.support.io;

import java.io.IOException;
import java.io.InputStream;

public abstract class ClassFileSource {
    private final String className;

    public ClassFileSource(String param1) {
        this.className = param1.substring(0, param1.length() - 6).replace('\\', '/');
    }

    public final String getClassName() {
        return this.className;
    }

    public boolean isModuleInfo() {
        return this.getClassName().equals("module-info");
    }

    public abstract InputStream openStream() throws IOException;
}

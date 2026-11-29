package com.preemptive.dasho;

import com.preemptive.dasho.HostResolver;

public interface Platform {
    public boolean isWindows();

    public boolean isMacOs();

    public String getNativePath(String var1);

    public String resolvePath(String var1);

    public String getLibraryName(String var1);

    public String getAbsolutePath(String var1);

    public HostResolver getLineSeparator();
}


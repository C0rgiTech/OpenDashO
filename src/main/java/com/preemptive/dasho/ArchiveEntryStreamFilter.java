package com.preemptive.dasho;

import java.io.InputStream;

public interface ArchiveEntryStreamFilter {
    public InputStream filterEntryStream(String var1, InputStream var2);
}


package com.preemptive.dasho.project.rules;

import java.io.InputStream;

public interface ArchiveEntryStreamFilter {
    public InputStream filterEntryStream(String var1, InputStream var2);
}

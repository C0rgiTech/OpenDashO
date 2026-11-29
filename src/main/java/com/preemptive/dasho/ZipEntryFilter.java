package com.preemptive.dasho;

import java.util.zip.ZipEntry;

public interface ZipEntryFilter {
    public boolean accept(ZipEntry var1);
}


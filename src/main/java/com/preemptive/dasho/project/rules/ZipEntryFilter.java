package com.preemptive.dasho.project.rules;

import java.util.zip.ZipEntry;

public interface ZipEntryFilter {
    public boolean accept(ZipEntry var1);
}

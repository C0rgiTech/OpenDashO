package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.project.rules.ExecutionTimingEntry;
import java.util.Calendar;
import java.util.Collection;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public interface CatalogEntryView {
    public int getMajorVersion();

    public int getPatchVersion();

    public int getMinorVersion();

    public String getVersionString();

    public String getDateTimeText();

    public Collection<ExecutionTimingEntry> readMemoryValues();

    public String getDescription();

    public Calendar getTimestamp();
}

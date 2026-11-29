package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.support.collections.CatalogEntryView;
import com.preemptive.dasho.app.analytics.CpuInfo;
import java.util.Calendar;
import java.util.Collection;

public final class DefaultSettings
implements CatalogEntryView {
    private static DefaultSettings INSTANCE;

    public static DefaultSettings getInstance() {
        if (INSTANCE != null) {
            return INSTANCE;
        }
        INSTANCE = new DefaultSettings();
        return INSTANCE;
    }

    private DefaultSettings() {
    }

    public Collection readMemoryValues() {
        return CpuInfo.getInstance().getProcessors();
    }

    public int getMajorVersion() {
        return 0;
    }

    public int getMinorVersion() {
        return 0;
    }

    public int getPatchVersion() {
        return 0;
    }

    public Calendar getTimestamp() {
        return null;
    }

    public String getDescription() {
        return null;
    }

    public String getVersionString() {
        return null;
    }

    public String getDateTimeText() {
        return null;
    }
}

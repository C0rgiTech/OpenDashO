package com.preemptive.dasho;

import com.preemptive.dasho.MemoryUsage;
import com.preemptive.dasho.XmlEscapeUtils;

public final class MemoryUsageItem
extends XmlEscapeUtils {
    private static final String MEMORY_KEY = "memory";
    private static final String AVAILABLE_KEY = "available";
    private static final String USED_KEY = "used";
    private final MemoryUsage memoryInfo = stringEncoder.getMetrics();

    public void writeSectionHeader(StringBuffer param1) {
        this.appendElementStart(param1, "memory");
    }

    public void writeSectionBody(StringBuffer param1) {
        XmlEscapeUtils.appendLongAttribute((StringBuffer)param1, (String)"available", (long)this.memoryInfo.availableMemory);
        XmlEscapeUtils.appendLongAttribute((StringBuffer)param1, (String)"used", (long)this.memoryInfo.usedMemory);
    }
}


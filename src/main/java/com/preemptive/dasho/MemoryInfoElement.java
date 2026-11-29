package com.preemptive.dasho;

import com.preemptive.dasho.MemoryInfo;
import com.preemptive.dasho.XmlEscapeUtils;

public final class MemoryInfoElement
extends XmlEscapeUtils {
    private static final String TAG_MEMORY = "memory";
    private static final String ATTR_TOTAL = "total";
    private static final String ATTR_CAPACITY = "capacity";
    private static final String ATTR_SPEED = "speed";
    private final MemoryInfo memoryInfo = stringEncoder.getThreadPool();

    public final boolean hasMemoryInfo() {
        if (this.memoryInfo.totalMemory > 0) return true;
        if (this.memoryInfo.speed > 0) return true;
        if (this.memoryInfo.capacity <= 0) return false;
        return true;
    }

    public void writeSectionHeader(StringBuffer param1) {
        this.appendElementStart(param1, "memory");
    }

    public void writeSectionBody(StringBuffer param1) {
        MemoryInfoElement.appendIntAttribute((StringBuffer)param1, (String)"total", (int)this.memoryInfo.totalMemory);
        MemoryInfoElement.appendIntAttribute((StringBuffer)param1, (String)"capacity", (int)this.memoryInfo.capacity);
        MemoryInfoElement.appendIntAttribute((StringBuffer)param1, (String)"speed", (int)this.memoryInfo.speed);
    }
}


package com.preemptive.dasho.support.logging;

import com.preemptive.dasho.app.analytics.CpuUtilizationItem;
import com.preemptive.dasho.app.analytics.MemoryUsageItem;
import com.preemptive.dasho.support.collections.UniqueIdGenerator;
import java.util.Hashtable;

public final class PerformanceProbe
extends AbstractReportElement {
    private static final String KEY_PROBE_TYPE = "performance-probe";
    private static final String KEY_NAME = "name";
    private final String probeName;
    private final MemoryUsageItem performanceCounter;
    private final CpuUtilizationItem timingRecord;

    public PerformanceProbe(UniqueIdGenerator param1, String param2, AttributionReportSection param3, Hashtable param4) {
        super(param1, param3, param4);
        this.probeName = param2;
        this.performanceCounter = new MemoryUsageItem();
        this.timingRecord = new CpuUtilizationItem();
    }

    public void writeSectionHeader(StringBuffer param1) {
        this.appendElementStart(param1, "performance-probe");
    }

    public void writeSectionBody(StringBuffer param1) {
        super.writeSectionBody(param1);
        PerformanceProbe.appendElement((StringBuffer)param1, (String)"name", (String)this.probeName);
    }

    public boolean hasChildren() {
        return true;
    }

    public void writeChildren(StringBuffer param1) {
        super.writeChildren(param1);
        this.performanceCounter.writeSectionHeader(param1);
        if (this.timingRecord.isAvailable()) {
            this.timingRecord.writeSectionHeader(param1);
        }
    }
}

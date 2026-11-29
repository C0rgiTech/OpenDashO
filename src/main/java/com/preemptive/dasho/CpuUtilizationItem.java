package com.preemptive.dasho;

import com.preemptive.dasho.XmlEscapeUtils;

public final class CpuUtilizationItem
extends XmlEscapeUtils {
    private static final String CPU_KEY = "cpu";
    private static final String UTILIZATION_KEY = "utilization";
    private final int utilization = stringEncoder.getProcessorCount();

    public void writeSectionHeader(StringBuffer param1) {
        this.appendElementStart(param1, "cpu");
    }

    public void writeSectionBody(StringBuffer param1) {
        CpuUtilizationItem.appendIntAttribute((StringBuffer)param1, (String)"utilization", (int)this.utilization);
    }

    public final boolean isAvailable() {
        if (this.utilization <= -1) return false;
        return true;
    }
}


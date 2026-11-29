package com.preemptive.dasho.support.logging;

import com.preemptive.dasho.project.rules.ExecutionTimingEntry;
import com.preemptive.dasho.project.xml.XmlEscapeUtils;
import java.util.Vector;

public final class CpuInfoReportSection
extends XmlEscapeUtils {
    private static final String NAME_KEY = "cpu";
    private static final String MANUFACTURER_KEY = "name";
    private static final String MODEL_KEY = "manufacturer";
    private static final String ADDRESS_WIDTH_KEY = "model";
    private static final String SPEED_KEY = "address-width";
    private static final String MAX_SPEED_KEY = "speed";
    private static final String CPU_KEY = "maxSpeed";
    private final ExecutionTimingEntry cpuInfo;

    private CpuInfoReportSection(ExecutionTimingEntry param1) {
        this.cpuInfo = param1;
    }

    public static Vector collectCpuInfo() {
        Vector<CpuInfoReportSection> v0 = new Vector<CpuInfoReportSection>();
        ExecutionTimingEntry[] v1 = stringEncoder.getProcessors();
        for (int v2 = 0; v2 < v1.length; ++v2) {
            v0.addElement(new CpuInfoReportSection(v1[v2]));
        }
        return v0;
    }

    public void writeSectionHeader(StringBuffer param1) {
        this.appendElementStart(param1, "cpu");
    }

    public void writeSectionBody(StringBuffer param1) {
        CpuInfoReportSection.appendElement((StringBuffer)param1, (String)"name", (String)this.cpuInfo.entryName);
        CpuInfoReportSection.appendElement((StringBuffer)param1, (String)"manufacturer", (String)this.cpuInfo.ownerName);
        CpuInfoReportSection.appendElement((StringBuffer)param1, (String)"model", (String)this.cpuInfo.memberDescriptor);
        CpuInfoReportSection.appendIntAttribute((StringBuffer)param1, (String)"address-width", (int)this.cpuInfo.opcode);
        CpuInfoReportSection.appendLongAttribute((StringBuffer)param1, (String)"speed", (long)this.cpuInfo.startNanos);
        CpuInfoReportSection.appendLongAttribute((StringBuffer)param1, (String)"maxSpeed", (long)this.cpuInfo.elapsedNanos);
    }
}

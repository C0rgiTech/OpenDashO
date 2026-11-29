package com.preemptive.dasho;

import com.preemptive.dasho.AttributionReportSection;
import com.preemptive.dasho.HostUserSessionBlock;
import com.preemptive.dasho.UniqueIdGenerator;
import java.util.Hashtable;

public class AppStopReport
extends HostUserSessionBlock {
    private static final String SECTION_NAME = "app-stop";

    public AppStopReport(UniqueIdGenerator param1, AttributionReportSection param2, Hashtable param3) {
        super(param1, param2, param3);
    }

    public void writeSectionHeader(StringBuffer param1) {
        this.appendElementStart(param1, "app-stop");
    }
}


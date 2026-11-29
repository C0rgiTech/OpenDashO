package com.preemptive.dasho;

import com.preemptive.dasho.AbstractReportElement;
import com.preemptive.dasho.AttributionReportSection;
import com.preemptive.dasho.UniqueIdGenerator;
import java.util.Hashtable;

public final class SessionStopReport
extends AbstractReportElement {
    private static final String SECTION_NAME = "session-stop";

    public SessionStopReport(UniqueIdGenerator param1, AttributionReportSection param2, Hashtable param3) {
        super(param1, param2, param3);
    }

    public void writeSectionHeader(StringBuffer param1) {
        this.appendElementStart(param1, "session-stop");
    }
}


package com.preemptive.dasho;

import com.preemptive.dasho.AbstractReportElement;
import com.preemptive.dasho.AttributionReportSection;
import com.preemptive.dasho.UniqueIdGenerator;
import java.util.Hashtable;

public final class TamperReport
extends AbstractReportElement {
    private static final String SECTION_NAME = "tamper";

    public TamperReport(UniqueIdGenerator param1, AttributionReportSection param2, Hashtable param3) {
        super(param1, param2, param3);
    }

    public void writeSectionHeader(StringBuffer param1) {
        this.appendElementStart(param1, SECTION_NAME);
    }
}


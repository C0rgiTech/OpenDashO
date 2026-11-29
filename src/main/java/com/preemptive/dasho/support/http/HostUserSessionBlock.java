package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.logging.AbstractReportElement;
import com.preemptive.dasho.support.logging.AttributionReportSection;
import com.preemptive.dasho.app.analytics.EnvironmentInfo;
import com.preemptive.dasho.support.logging.MessagePlaceholder;
import com.preemptive.dasho.support.collections.UniqueIdGenerator;
import java.util.Hashtable;

public abstract class HostUserSessionBlock
extends AbstractReportElement {
    private final EnvironmentInfo hostInfo = new EnvironmentInfo();
    private final MessagePlaceholder userInfo = new MessagePlaceholder();

    public HostUserSessionBlock(UniqueIdGenerator param1, AttributionReportSection param2, Hashtable param3) {
        this(param1, param2, param3, System.currentTimeMillis());
    }

    public HostUserSessionBlock(UniqueIdGenerator param1, AttributionReportSection param2, Hashtable param3, long param4) {
        super(param1, param2, param3, param4);
    }

    public final void writeChildren(StringBuffer param1) {
        super.writeChildren(param1);
        this.hostInfo.writeSectionHeader(param1);
        this.userInfo.writeSectionHeader(param1);
    }

    public boolean hasChildren() {
        return true;
    }
}

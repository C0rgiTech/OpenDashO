package com.preemptive.dasho.support.concurrent;

import com.preemptive.dasho.support.logging.AttributionReportSection;
import com.preemptive.dasho.support.collections.UniqueIdGenerator;
import java.util.Hashtable;

public class ContextSnapshot {
    private final UniqueIdGenerator request;
    private final AttributionReportSection config;
    private final Hashtable attributes;
    private final long createdAt;

    public ContextSnapshot(UniqueIdGenerator param1, AttributionReportSection param2, Hashtable param3) {
        this.request = param1;
        this.config = param2;
        this.attributes = param3;
        this.createdAt = System.currentTimeMillis();
    }

    public UniqueIdGenerator getRequest() {
        return this.request;
    }

    public AttributionReportSection getConfig() {
        return this.config;
    }

    public Hashtable getAttributes() {
        return this.attributes;
    }

    public long getCreatedAt() {
        return this.createdAt;
    }
}

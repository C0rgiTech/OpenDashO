package com.preemptive.dasho;

import com.preemptive.dasho.ContextSnapshot;
import com.preemptive.dasho.HostUserSessionBlock;

public class AppStartEvent
extends HostUserSessionBlock {
    private static final String EVENT_NAME = "app-start";

    public AppStartEvent(ContextSnapshot param1) {
        super(param1.getRequest(), param1.getConfig(), param1.getAttributes(), param1.getCreatedAt());
    }

    public void writeSectionHeader(StringBuffer param1) {
        this.appendElementStart(param1, "app-start");
    }
}


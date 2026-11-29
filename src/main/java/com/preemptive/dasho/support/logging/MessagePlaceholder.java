package com.preemptive.dasho.support.logging;

import com.preemptive.dasho.project.xml.XmlEscapeUtils;

public final class MessagePlaceholder
extends XmlEscapeUtils {
    private static final String USER_KEY = "user";
    private static final String NAME_KEY = "name";
    private final String userName = MessagePlaceholder.toHex(stringEncoder.getPlatformVersion());

    public void writeSectionHeader(StringBuffer param1) {
        this.appendElementStart(param1, "user");
    }

    public void writeSectionBody(StringBuffer param1) {
        MessagePlaceholder.appendStringAttribute((StringBuffer)param1, (String)"name", (String)this.userName);
    }
}

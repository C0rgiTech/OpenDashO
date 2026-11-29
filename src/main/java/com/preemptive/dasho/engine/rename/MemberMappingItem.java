package com.preemptive.dasho.engine.rename;
import com.preemptive.dasho.app.SupportKitLoader;


import com.preemptive.dasho.project.xml.XmlEscapeUtils;

public final class MemberMappingItem
extends XmlEscapeUtils {
    private static final String DOMAIN_KEY = "domain";
    private static final String NAME_KEY = "name";
    private static final String MEMBER_KEY = "member";
    private final String mappedMemberName = SupportKitLoader.getSupportKit().getHostName();

    public void writeSectionHeader(StringBuffer param1) {
        this.appendElementStart(param1, "domain");
    }

    public void writeSectionBody(StringBuffer param1) {
        MemberMappingItem.appendBooleanAttribute((StringBuffer)param1, (String)"member", (this.mappedMemberName != null ? 1 : 0) != 0);
        MemberMappingItem.appendStringAttribute((StringBuffer)param1, (String)"name", (String)this.mappedMemberName);
    }
}

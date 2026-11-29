package com.preemptive.dasho.support.time;
import com.preemptive.dasho.app.SupportKitLoader;


import com.preemptive.dasho.project.xml.XmlEscapeUtils;

public final class TimeZoneItem
extends XmlEscapeUtils {
    private static final String TIME_ZONE_KEY = "time-zone";
    private static final String ZONE_KEY = "zone";
    private static final String DST_KEY = "dst";
    private final TimeZoneState timeZoneInfo = SupportKitLoader.getSupportKit().getServerUrl();

    public void writeSectionHeader(StringBuffer param1) {
        this.appendElementStart(param1, "time-zone");
    }

    public void writeSectionBody(StringBuffer param1) {
        TimeZoneItem.appendIntAttribute((StringBuffer)param1, (String)"zone", (int)this.timeZoneInfo.offsetMinutes);
        TimeZoneItem.appendBooleanAttribute((StringBuffer)param1, (String)"dst", (boolean)this.timeZoneInfo.daylightSaving);
    }
}

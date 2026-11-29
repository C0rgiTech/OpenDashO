package com.preemptive.dasho.support.logging;

import com.preemptive.dasho.support.time.Iso8601Date;
import com.preemptive.dasho.project.xml.XmlEscapeUtils;

public final class AttributionReportSection
extends XmlEscapeUtils {
    private static final String BINARY_KEY = "binary";
    private static final String ID_KEY = "id";
    private static final String MODIFIED_KEY = "modified";
    private static final String NAME_KEY = "name";
    private static final String VERSION_KEY = "version";
    private static final String TYPE_KEY = "type";
    private static final String METHOD_KEY = "method";
    private final String binary;
    private final String stringField;
    private final long modified;
    private final String name;
    private final String version;
    private final String type;

    public AttributionReportSection(String param1, long param2, String param4, String param5, String param6, String param7) {
        this.binary = param1;
        this.modified = param2;
        this.stringField = param4;
        this.name = param5;
        this.version = param6;
        this.type = param7;
    }

    public final boolean hasData() {
        if (this.binary != null) return true;
        if (this.modified != 0L) return true;
        if (this.stringField != null) return true;
        if (this.name != null) return true;
        if (this.version != null) return true;
        if (this.type == null) return false;
        return true;
    }

    public void writeSectionHeader(StringBuffer param1) {
        this.appendElementStart(param1, "binary");
    }

    public void writeSectionBody(StringBuffer param1) {
        AttributionReportSection.appendElement((StringBuffer)param1, (String)"id", (String)this.binary);
        if (this.modified != 0L) {
            AttributionReportSection.appendStringAttribute((StringBuffer)param1, (String)"modified", (String)new Iso8601Date(this.modified).toString());
        }
        AttributionReportSection.appendElement((StringBuffer)param1, (String)"name", (String)this.stringField);
        AttributionReportSection.appendElement((StringBuffer)param1, (String)"version", (String)this.name);
        AttributionReportSection.appendElement((StringBuffer)param1, (String)"type", (String)this.version);
        AttributionReportSection.appendElement((StringBuffer)param1, (String)"method", (String)this.type);
    }
}

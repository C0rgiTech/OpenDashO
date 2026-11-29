package com.preemptive.dasho.support.logging;

import com.preemptive.dasho.support.time.Iso8601Date;
import com.preemptive.dasho.support.collections.UniqueIdGenerator;
import com.preemptive.dasho.project.xml.XmlEscapeUtils;
import java.util.Enumeration;
import java.util.Hashtable;

public abstract class AbstractReportElement
extends XmlEscapeUtils {
    private static final String GENERATED_ATTRIBUTE = "generated";
    private static final String ID_ATTRIBUTE = "id";
    private static final String SESSION_ATTRIBUTE = "session";
    private static final String PROPERTY_OPEN = "<property name=\"";
    private static final String PROPERTY_VALUE_SEPARATOR = "\" value=\"";
    private static final String PROPERTY_CLOSE = "/>\n";
    private static final String DECIMAL_TYPE = " type=\"decimal\"";
    public final UniqueIdGenerator ijField = new UniqueIdGenerator();
    private final UniqueIdGenerator session;
    private final long timestamp;
    private final AttributionReportSection duration;
    private final StringBuffer properties = new StringBuffer();

    public AbstractReportElement(UniqueIdGenerator param1, AttributionReportSection param2, Hashtable param3) {
        this(param1, param2, param3, System.currentTimeMillis());
    }

    public AbstractReportElement(UniqueIdGenerator param1, AttributionReportSection param2, Hashtable param3, long param4) {
        this.session = param1;
        this.timestamp = param4;
        this.duration = param2;
        if (param3 != null && param3.size() > 0) {
            Enumeration v6 = param3.keys();
            while (v6.hasMoreElements()) {
                Object v8;
                var v7 = v6.nextElement();
                if (v7 == param3 || (v8 = param3.get(v7)) == param3) continue;
                this.addProperty(v7, v8);
            }
        }
    }

    public void writeSectionBody(StringBuffer param1) {
        AbstractReportElement.appendStringAttribute((StringBuffer)param1, (String)"generated", (String)new Iso8601Date(this.timestamp).toString());
        AbstractReportElement.appendStringAttribute((StringBuffer)param1, (String)"id", (String)this.ijField.toString());
        AbstractReportElement.appendStringAttribute((StringBuffer)param1, (String)"session", (String)this.session.toString());
    }

    public boolean hasChildren() {
        if (this.duration != null) {
            if (this.duration.hasData()) return true;
        }
        if (this.properties.length() <= 0) return false;
        return true;
    }

    public void writeChildren(StringBuffer param1) {
        if (this.duration != null && this.duration.hasData()) {
            this.duration.writeSectionHeader(param1);
        }
        if (this.properties.length() <= 0) return;
        param1.append(this.properties);
    }

    private final void addProperty(Object param1, Object param2) {
        String v3 = truncate(param1.toString(), 2000);
        if (v3.length() <= 0) return;
        this.properties.append("<property name=\"");
        escape(this.properties, v3).append("\" value=\"");
        if (param2 != null) {
            escape(this.properties, truncate(param2.toString(), 4000));
        }
        this.properties.append('\"');
        if (param2 instanceof Byte || param2 instanceof Double || param2 instanceof Float || param2 instanceof Integer || param2 instanceof Long || param2 instanceof Short) {
            this.properties.append(" type=\"decimal\"");
        }
        this.properties.append("/>\n");
    }
}

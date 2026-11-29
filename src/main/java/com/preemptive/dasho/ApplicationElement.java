package com.preemptive.dasho;
import javax.swing.JComponent;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.Action;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;

import com.preemptive.dasho.XmlEscapeUtils;

public final class ApplicationElement
extends XmlEscapeUtils {
    private static final String TAG_APPLICATION = "application";
    private static final String ATTR_ID = "id";
    private static final String ATTR_NAME = "name";
    private static final String ATTR_VERSION = "version";
    private static final String ATTR_TYPE = "type";
    private static final String ATTR_INSTANCE = "instance";
    private final String stringField;
    private final String name;
    private final String version;
    private final String type;
    private final String instance;

    public ApplicationElement(String param1, String param2, String param3, String param4, String param5) {
        this.stringField = param1;
        this.name = param2;
        this.version = param3;
        this.type = param4;
        this.instance = param5;
    }

    public String getId() {
        return this.stringField;
    }

    public void writeSectionHeader(StringBuffer param1) {
        this.appendElementStart(param1, "application");
    }

    public void writeSectionBody(StringBuffer param1) {
        XmlEscapeUtils.appendStringAttribute((StringBuffer)param1, (String)"id", (String)this.stringField);
        XmlEscapeUtils.appendElement((StringBuffer)param1, (String)"name", (String)this.name);
        XmlEscapeUtils.appendElement((StringBuffer)param1, (String)"version", (String)this.version);
        XmlEscapeUtils.appendElement((StringBuffer)param1, (String)"type", (String)this.type);
        XmlEscapeUtils.appendElement((StringBuffer)param1, (String)"instance", (String)this.instance);
    }

}


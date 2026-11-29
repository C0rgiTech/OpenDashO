package com.preemptive.dasho;
import javax.swing.JComponent;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.Action;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;

import com.preemptive.dasho.ClassFileStamp;
import com.preemptive.dasho.SystemProfileReportSection;
import com.preemptive.dasho.XmlEscapeUtils;

public final class EnvironmentInfo
extends XmlEscapeUtils {
    private static final String host = "host";
    private static final String ipAddress = "ip";
    private static final String locale = "locale";
    private static final String name = "name";
    private static final String sourceLanguage = "src-lang";
    private static final String sourceLanguageVersion = "src-lang-ver";
    private final ClassFileStamp licenseInfo = stringEncoder.getErrorHandler();
    private final SystemProfileReportSection hardwareInfo = new SystemProfileReportSection();

    public void writeSectionHeader(StringBuffer param1) {
        this.appendElementStart(param1, "host");
    }

    public void writeSectionBody(StringBuffer param1) {
        EnvironmentInfo.appendStringAttribute((StringBuffer)param1, (String)"ip", (String)this.licenseInfo.packageName);
        EnvironmentInfo.appendStringAttribute((StringBuffer)param1, (String)"locale", (String)this.licenseInfo.sourceFile);
        EnvironmentInfo.appendStringAttribute((StringBuffer)param1, (String)"src-lang", (String)this.licenseInfo.timestamp);
        EnvironmentInfo.appendStringAttribute((StringBuffer)param1, (String)"src-lang-ver", (String)this.licenseInfo.checksum);
        EnvironmentInfo.appendElement((StringBuffer)param1, (String)"name", (String)EnvironmentInfo.toHex((String)this.licenseInfo.className));
    }

    public boolean hasChildren() {
        return true;
    }

    public void writeChildren(StringBuffer param1) {
        this.hardwareInfo.writeSectionHeader(param1);
    }

}


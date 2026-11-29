package com.preemptive.dasho;
import javax.swing.JComponent;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.Action;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;

import com.preemptive.dasho.XmlEscapeUtils;

public final class CompanyInfoElement
extends XmlEscapeUtils {
    private static final String TAG_COMPANY = "company";
    private static final String ATTR_ID = "id";
    private static final String ATTR_NAME = "name";
    private final String companyName;
    private final String companyId;

    public CompanyInfoElement(String param1, String param2) {
        this.companyName = param1;
        this.companyId = param2;
    }

    public String getId() {
        return this.companyId;
    }

    public void writeSectionHeader(StringBuffer param1) {
        this.appendElementStart(param1, "company");
    }

    public void writeSectionBody(StringBuffer param1) {
        CompanyInfoElement.appendStringAttribute((StringBuffer)param1, (String)"id", (String)this.companyId);
        CompanyInfoElement.appendElement((StringBuffer)param1, (String)"name", (String)this.companyName);
    }

}


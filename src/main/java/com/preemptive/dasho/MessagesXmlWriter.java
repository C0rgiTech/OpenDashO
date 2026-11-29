package com.preemptive.dasho;
import javax.swing.JComponent;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.Action;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;

import com.preemptive.dasho.AbstractReportElement;
import com.preemptive.dasho.Iso8601Date;
import com.preemptive.dasho.UniqueIdGenerator;
import com.preemptive.dasho.XmlEscapeUtils;
import java.util.Vector;

public final class MessagesXmlWriter
extends XmlEscapeUtils {
    private static final String MESSAGES_ELEMENT = "messages";
    private static final String PROTOCOL_ATTRIBUTE = "protocol";
    private static final String ID_ATTRIBUTE = "id";
    private static final String MESSAGE_GROUP_ATTRIBUTE = "message-group";
    private static final String SENT_ATTRIBUTE = "sent";
    private static final String XMLNS_XSI;
    private static final String XSI_SCHEMA_URL;
    private static final String AGENT_NAME;
    private static final String AGENT_VERSION;
    private static final String XML_SCHEMA_LOCATION;
    private static final String XMLNS_XSI_PREFIX;
    private final UniqueIdGenerator messageBuffer = new UniqueIdGenerator();
    private final UniqueIdGenerator sentBuffer;
    private final String messageId;
    private final String agentName;
    private final String errorMessage;

    public MessagesXmlWriter(UniqueIdGenerator param1, String param2, String param3, String param4) {
        this.sentBuffer = param1;
        this.messageId = param2;
        this.agentName = param3;
        this.errorMessage = param4;
    }

    public static String nextMessage(Vector param0) {
        StringBuffer v1 = new StringBuffer();
        int v2 = 0;
        while (v2 < param0.size()) {
            ((AbstractReportElement)param0.elementAt(v2)).writeSectionHeader(v1);
            ++v2;
        }
        return v1.toString();
    }

    public void writeSectionHeader(StringBuffer param1) {
        this.appendElementStart(param1, "messages");
    }

    public void writeSectionBody(StringBuffer param1) {
        MessagesXmlWriter.appendStringAttribute((StringBuffer)param1, (String)"xmlns:xsi", (String)"http://www.w3.org/2001/XMLSchema-instance");
        MessagesXmlWriter.appendStringAttribute((StringBuffer)param1, (String)"xsi:noNamespaceSchemaLocation", (String)"http://schemas.preemptive.com/services/messaging");
        MessagesXmlWriter.appendStringAttribute((StringBuffer)param1, (String)"agent-name", (String)stringEncoder.getLanguageName());
        MessagesXmlWriter.appendStringAttribute((StringBuffer)param1, (String)"agent-version", (String)stringEncoder.getApplicationName());
        MessagesXmlWriter.appendIntegerAttribute((StringBuffer)param1, (String)"protocol", (int)3);
        MessagesXmlWriter.appendStringAttribute((StringBuffer)param1, (String)"id", (String)this.messageBuffer.toString());
        MessagesXmlWriter.appendStringAttribute((StringBuffer)param1, (String)"message-group", (String)this.sentBuffer.toString());
        MessagesXmlWriter.appendStringAttribute((StringBuffer)param1, (String)"sent", (String)new Iso8601Date().toString());
    }

    public boolean hasChildren() {
        if (this.errorMessage.length() <= 0) return false;
        return true;
    }

    public void writeChildren(StringBuffer param1) {
        super.writeChildren(param1);
        param1.append(this.messageId).append(this.agentName).append(this.errorMessage);
    }

    static {
        XML_SCHEMA_LOCATION = "agent-name";
        XMLNS_XSI_PREFIX = "agent-version";
        XMLNS_XSI = "xmlns:xsi";
        XSI_SCHEMA_URL = "http://www.w3.org/2001/XMLSchema-instance";
        AGENT_NAME = "xsi:noNamespaceSchemaLocation";
        AGENT_VERSION = "http://schemas.preemptive.com/services/messaging";
    }

}


package com.preemptive.dasho.support.logging;

import com.preemptive.dasho.bytecode.instructions.StackFrame;
import com.preemptive.dasho.project.xml.XmlEscapeUtils;
import java.util.Vector;

public class ExceptionElement
extends XmlEscapeUtils {
    private static final String TAG_EXCEPTION = "exception";
    private static final String ATTR_SEQ = "seq";
    private static final String ATTR_MESSAGE = "message";
    private static final String ATTR_EXCEPTION_TYPE = "exceptionType";
    private int seq;
    private final String exceptionType;
    private final String message;
    private final Vector children = new Vector();

    public ExceptionElement(String param1, String param2) {
        this.exceptionType = param1;
        this.message = param2;
    }

    public final void setSeq(int param1) {
        this.seq = param1;
    }

    public void addChild(StackFrame param1) {
        param1.setLineNumber(this.children.size());
        this.children.addElement(param1);
    }

    public void writeSectionHeader(StringBuffer param1) {
        this.appendElementStart(param1, "exception");
    }

    public boolean hasChildren() {
        return super.hasChildren() || !this.children.isEmpty();
    }

    public void writeSectionBody(StringBuffer param1) {
        super.writeSectionBody(param1);
        XmlEscapeUtils.appendIntAttribute((StringBuffer)param1, (String)"seq", (int)this.seq);
        XmlEscapeUtils.appendStringAttribute((StringBuffer)param1, (String)"exceptionType", (String)this.exceptionType);
        XmlEscapeUtils.appendElement((StringBuffer)param1, (String)"message", (String)this.message);
    }

    public void writeChildren(StringBuffer param1) {
        super.writeChildren(param1);
        int v2 = this.children.size();
        int v3 = 0;
        while (v3 < v2) {
            ((StackFrame)this.children.elementAt(v3)).writeSectionHeader(param1);
            ++v3;
        }
        return;
    }
}

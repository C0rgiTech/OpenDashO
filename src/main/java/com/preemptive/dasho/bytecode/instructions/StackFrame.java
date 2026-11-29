package com.preemptive.dasho.bytecode.instructions;

import com.preemptive.dasho.project.xml.XmlEscapeUtils;

public class StackFrame
extends XmlEscapeUtils {
    private static final String className = "stack";
    private static final String methodName = "seq";
    private static final String fileName = "type";
    private static final String lineNumber = "method";
    private static final String nativeMethod = "file";
    private static final String classLoaderName = "line";
    private int moduleName;
    private final String moduleVersion;
    private final String frameIndex;
    private final String sourceKind;
    private final long flags;

    public static final StackFrame copy() {
        return new StackFrame("Unknown", "Unknown", "Unknown", 0L);
    }

    public StackFrame(String param1, String param2, String param3, long param4) {
        this.moduleVersion = param1;
        this.frameIndex = param2;
        this.sourceKind = param3;
        this.flags = param4;
    }

    public final void setLineNumber(int param1) {
        this.moduleName = param1;
    }

    public void writeSectionHeader(StringBuffer param1) {
        this.appendElementStart(param1, "stack");
    }

    public void writeSectionBody(StringBuffer param1) {
        super.writeSectionBody(param1);
        StackFrame.appendIntegerAttribute((StringBuffer)param1, (String)"seq", (int)this.moduleName);
        StackFrame.appendStringAttribute((StringBuffer)param1, (String)"type", (String)this.moduleVersion);
        StackFrame.appendStringAttribute((StringBuffer)param1, (String)"method", (String)this.frameIndex);
        StackFrame.appendElement((StringBuffer)param1, (String)"file", (String)this.sourceKind);
        StackFrame.appendLongAttribute((StringBuffer)param1, (String)"line", (long)this.flags);
    }
}

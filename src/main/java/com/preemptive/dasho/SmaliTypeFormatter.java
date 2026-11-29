package com.preemptive.dasho;

import com.preemptive.dasho.DebugTextWriter;
import com.preemptive.dasho.DiagnosticLocation;
import com.preemptive.dasho.DiagnosticMessage2;
import com.preemptive.dasho.FieldReference2;
import com.preemptive.dasho.IndexedTypeItem;
import com.preemptive.dasho.PriorityValue;
import com.preemptive.dasho.QualifiedName;
import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;

public class SmaliTypeFormatter {
    public static final SmaliTypeFormatter INSTANCE = new SmaliTypeFormatter();

    public DebugTextWriter newWriter(Writer param1) {
        return new DebugTextWriter(param1);
    }

    public String formatMethodReference(DiagnosticMessage2 param1) {
        StringWriter v2 = new StringWriter();
        try {
            this.newWriter(v2).writeInvokeDynamicHandle(param1);
        }
        catch (IOException iOException) {
            throw new AssertionError((Object)"Unexpected IOException");
        }
        return v2.toString();
    }

    public String formatMethodPrototype(DiagnosticMessage2 param1) {
        StringWriter v2 = new StringWriter();
        try {
            this.newWriter(v2).writeInvokeDynamicArgument(param1);
            return v2.toString();
        }
        catch (IOException iOException) {
            throw new AssertionError((Object)"Unexpected IOException");
        }
    }

    public String formatPrototype(QualifiedName param1) {
        StringWriter v2 = new StringWriter();
        try {
            this.newWriter(v2).writeConstant(param1);
            return v2.toString();
        }
        catch (IOException iOException) {
            throw new AssertionError((Object)"Unexpected IOException");
        }
    }

    public String formatFieldReference(FieldReference2 param1) {
        StringWriter v2 = new StringWriter();
        try {
            this.newWriter(v2).writeMethodHandle(param1);
            return v2.toString();
        }
        catch (IOException iOException) {
            throw new AssertionError((Object)"Unexpected IOException");
        }
    }

    public String formatFieldDefinition(FieldReference2 param1) {
        StringWriter v2 = new StringWriter();
        try {
            this.newWriter(v2).writeFieldHandle(param1);
        }
        catch (IOException iOException) {
            throw new AssertionError((Object)"Unexpected IOException");
        }
        return v2.toString();
    }

    public String formatCallSite(IndexedTypeItem param1) {
        StringWriter v2 = new StringWriter();
        try {
            this.newWriter(v2).writeLabel(param1);
            return v2.toString();
        }
        catch (IOException iOException) {
            throw new AssertionError((Object)"Unexpected IOException");
        }
    }

    public String formatMethodHandle(DiagnosticLocation param1) {
        StringWriter v2 = new StringWriter();
        try {
            this.newWriter(v2).writeLocalVariable(param1);
            return v2.toString();
        }
        catch (IOException iOException) {
            throw new AssertionError((Object)"Unexpected IOException");
        }
    }

    public String formatQuoted(CharSequence param1) {
        StringWriter v2 = new StringWriter();
        try {
            this.newWriter(v2).writeType(param1);
            return v2.toString();
        }
        catch (IOException iOException) {
            throw new AssertionError((Object)"Unexpected IOException");
        }
    }

    public String formatValue(PriorityValue param1) {
        StringWriter v2 = new StringWriter();
        try {
            this.newWriter(v2).writeHandleKind(param1);
            return v2.toString();
        }
        catch (IOException iOException) {
            throw new AssertionError((Object)"Unexpected IOException");
        }
    }
}


package com.preemptive.dasho;

import com.preemptive.dasho.DashoLogger;
import com.preemptive.dasho.DiagnosticOutput;
import com.preemptive.dasho.SeverityMessage;
import com.preemptive.dasho.StringUtils;
import java.io.OutputStream;
import java.io.PrintStream;

public class LogPrintStream
extends PrintStream
implements DiagnosticOutput {
    private boolean debugEnabled;
    private boolean verboseEnabled;
    private boolean quiet;
    private boolean printStackTraces;
    private final PrintStream OUTPUT;

    public LogPrintStream(OutputStream param1) {
        super(param1, true);
        this.OUTPUT = this;
        DashoLogger.getInstance().attach(this);
    }

    public LogPrintStream(OutputStream param1, OutputStream param2) {
        super(param1, true);
        this.OUTPUT = param2 != null ? new PrintStream(param2) : this;
        DashoLogger.getInstance().attach(this);
    }

    @Override
    public final void printMessage(SeverityMessage param1) {
        if (param1 == null) {
            return;
        }
        if (!this.verboseEnabled || param1.getSeverity() != 2) {
            this.printMessage2(param1);
            return;
        }
    }

    public final void warn(String param1) {
        if (this.isVerboseEnabled()) {
            this.println(param1);
        }
    }

    public final void verbose(String param1) {
        if (this.isEnabled()) {
            this.println(param1);
        }
    }

    public void printMessage2(SeverityMessage param1) {
        PrintStream v2 = param1.getSeverity() == 0 ? this.OUTPUT : this;
        v2.println(param1.toString());
    }

    public void printException(Exception param1) {
        this.printThrowableWithStack(param1, false);
    }

    public void printThrowable(Throwable param1) {
        this.printThrowableWithStack(param1, true);
    }

    private final void printThrowableWithStack(Throwable param1, boolean param2) {
        String v3 = param1.getMessage();
        String v4 = StringUtils.isNumeric(v3) ? param1.toString() : v3;
        this.printMessage2(new SeverityMessage(0, v4){});
        if (!param2) {
            if (!this.debugEnabled) return;
        }
        param1.printStackTrace(this.OUTPUT);
    }

    public final void setDebugEnabled(boolean param1) {
        this.debugEnabled = param1;
    }

    public final boolean isDebugEnabled() {
        return this.debugEnabled;
    }

    public final void printErrorException(Exception param1) {
        if (param1 != null && this.debugEnabled) {
            param1.printStackTrace(this.OUTPUT);
        }
    }

    public final boolean isVerboseEnabled() {
        if (!this.quiet) {
            if (!this.printStackTraces) return false;
        }
        if (this.verboseEnabled) return false;
        return true;
    }

    public final void setVerboseEnabled(boolean param1) {
        this.quiet = param1;
    }

    @Override
    public final boolean isEnabled() {
        if (!this.printStackTraces) return false;
        if (this.verboseEnabled) return false;
        return true;
    }

    public final void setQuiet(boolean param1) {
        this.printStackTraces = param1;
    }

    public final boolean isPrintStackTraces() {
        return this.verboseEnabled;
    }

    public final void setPrintStackTraces(boolean param1) {
        this.verboseEnabled = param1;
    }

    @Override
    public void flush() {
        super.flush();
        if (this.OUTPUT != this) {
            this.OUTPUT.flush();
        }
    }
}


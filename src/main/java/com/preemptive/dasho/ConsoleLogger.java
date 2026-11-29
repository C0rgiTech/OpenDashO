package com.preemptive.dasho;

import com.preemptive.dasho.DiagnosticOutput;
import com.preemptive.dasho.SeverityMessage;

public class ConsoleLogger
implements DiagnosticOutput {
    private boolean verbose;

    public ConsoleLogger() {
        this(false);
    }

    public ConsoleLogger(boolean param1) {
        this.verbose = param1;
    }

    @Override
    public boolean isEnabled() {
        return this.verbose;
    }

    @Override
    public void println(String param1) {
        System.out.println(param1);
    }

    @Override
    public void printMessage(SeverityMessage param1) {
        System.out.println(param1.toString());
    }
}


package com.preemptive.dasho;

import com.preemptive.dasho.SeverityMessage;

public interface DiagnosticOutput {
    public boolean isEnabled();

    public void println(String var1);

    public void printMessage(SeverityMessage var1);
}


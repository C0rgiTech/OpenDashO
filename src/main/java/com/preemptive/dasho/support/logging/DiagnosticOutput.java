package com.preemptive.dasho.support.logging;


public interface DiagnosticOutput {
    public boolean isEnabled();

    public void println(String var1);

    public void printMessage(SeverityMessage var1);
}

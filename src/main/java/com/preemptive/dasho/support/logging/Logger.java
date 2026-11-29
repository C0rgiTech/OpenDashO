package com.preemptive.dasho.support.logging;

public interface Logger {
    public String getLogFileName();

    public void debug2(String var1, Object ... var2);

    public void debug(Throwable var1);

    public void warnWithError(String var1, Throwable var2);

    public void info(String var1, Object ... var2);

    public void debugWithError(String var1, Throwable var2);

    public boolean isDebugEnabled();

    public void setDebugEnabled(boolean var1);

    public void debug(String var1, Object ... var2);

    public void debugElapsed(String var1, long var2);

    public void debugThrowable(Throwable var1);

    public void debugThrowableMessage(String var1, Throwable var2);

    public Logger getLogger(String var1);

    public void fatal(Throwable var1);
}

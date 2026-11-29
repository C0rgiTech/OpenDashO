package com.preemptive.dasho;

import com.preemptive.dasho.ProgressEventListener;
import java.io.Serializable;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class JdkLoggerAdapter
implements ProgressEventListener,
Serializable {
    private final String LOGGER_NAME;
    private transient Logger logger;

    public JdkLoggerAdapter(String param1) {
        this.LOGGER_NAME = param1;
    }

    public boolean equals(Object param1) {
        if (!(param1 instanceof JdkLoggerAdapter)) return false;
        if (!this.LOGGER_NAME.equals(((JdkLoggerAdapter)param1).LOGGER_NAME)) return false;
        return true;
    }

    public int hashCode() {
        return this.LOGGER_NAME.hashCode();
    }

    @Override
    public void processData(Object param1) {
        this.processFailure(param1, null);
    }

    @Override
    public void processFailure(Object param1, Throwable param2) {
        JdkLoggerAdapter.doLog(this.getLogger(), Level.FINE, String.valueOf(param1), param2);
    }

    @Override
    public void processResponse(Object param1) {
        this.processException(param1, null);
    }

    @Override
    public void processException(Object param1, Throwable param2) {
        JdkLoggerAdapter.doLog(this.getLogger(), Level.SEVERE, String.valueOf(param1), param2);
    }

    @Override
    public void processComplete(Object param1) {
        this.logInfo(param1, null);
    }

    public void logInfo(Object param1, Throwable param2) {
        JdkLoggerAdapter.doLog(this.getLogger(), Level.INFO, String.valueOf(param1), param2);
    }

    @Override
    public void processStart(Object param1) {
        this.logFine(param1, null);
    }

    public void logFine(Object param1, Throwable param2) {
        JdkLoggerAdapter.doLog(this.getLogger(), Level.FINEST, String.valueOf(param1), param2);
    }

    @Override
    public void processSuccess(Object param1) {
        this.processError(param1, null);
    }

    @Override
    public void processError(Object param1, Throwable param2) {
        JdkLoggerAdapter.doLog(this.getLogger(), Level.WARNING, String.valueOf(param1), param2);
    }

    @Override
    public boolean isProcessRunning() {
        return this.getLogger().isLoggable(Level.FINE);
    }

    @Override
    public boolean isRequestTransmitted() {
        return this.getLogger().isLoggable(Level.SEVERE);
    }

    @Override
    public boolean isProcessComplete() {
        return this.getLogger().isLoggable(Level.INFO);
    }

    @Override
    public boolean isProcessCancelled() {
        return this.getLogger().isLoggable(Level.WARNING);
    }

    private final Logger getLogger() {
        if (this.logger == null) {
            this.logger = Logger.getLogger(this.LOGGER_NAME);
        }
        return this.logger;
    }

    private static void doLog(Logger param0, Level param1, String param2, Throwable param3) {
        if (!param0.isLoggable(param1)) return;
        Throwable v4 = new Throwable();
        StackTraceElement[] v5 = v4.getStackTrace();
        String v6 = "unknown";
        String v7 = "unknown";
        if (v5 != null && v5.length > 2) {
            StackTraceElement v8 = v5[2];
            v6 = v8.getClassName();
            v7 = v8.getMethodName();
        }
        if (param3 != null) {
            param0.logp(param1, v6, v7, param2, param3);
            return;
        }
        param0.logp(param1, v6, v7, param2);
    }
}


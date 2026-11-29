package com.preemptive.dasho;

import com.preemptive.dasho.InvalidInputException;
import com.preemptive.dasho.LogPrintStream;
import com.preemptive.dasho.UnsupportedFormatException;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;

public class LogHandler
extends Handler {
    private LogPrintStream printStream;

    public LogHandler(LogPrintStream param1) {
        this.printStream = param1;
    }

    @Override
    public void publish(LogRecord param1) {
        int v2 = param1.getLevel().intValue();
        String v3 = param1.getMessage();
        if (v2 >= Level.WARNING.intValue()) {
            this.printStream.printMessage(new UnsupportedFormatException(v3));
        } else if (v2 >= Level.INFO.intValue()) {
            this.printStream.printMessage(new InvalidInputException(v3));
        } else {
            this.printStream.println(v3);
        }
        Throwable v4 = param1.getThrown();
        if (v4 == null) return;
        if (!(v4 instanceof Exception)) {
            this.printStream.printThrowable(v4);
            return;
        }
        this.printStream.printErrorException((Exception)v4);
    }

    @Override
    public void flush() {
        this.printStream.flush();
    }

    @Override
    public void close() throws SecurityException {
    }
}


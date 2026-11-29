package com.preemptive.dasho;

import com.preemptive.dasho.LogHandler;
import com.preemptive.dasho.LogPrintStream;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogManager;
import java.util.logging.Logger;

public class DashoLogger
extends Logger {
    private static final DashoLogger INSTANCE = new DashoLogger();
    private boolean verbose = false;

    public static DashoLogger getInstance() {
        return INSTANCE;
    }

    private DashoLogger() {
        super("DASHO_LOGGER", null);
        this.setLevel(Level.ALL);
        LogManager.getLogManager().addLogger(this);
    }

    public void attach(LogPrintStream param1) {
        INSTANCE.setUseParentHandlers(false);
        this.verbose = param1.isVerboseEnabled();
        for (Handler v5 : INSTANCE.getHandlers()) {
            INSTANCE.removeHandler(v5);
        }
        INSTANCE.addHandler(new LogHandler(param1));
    }

    public boolean isVerbose() {
        return this.verbose;
    }
}


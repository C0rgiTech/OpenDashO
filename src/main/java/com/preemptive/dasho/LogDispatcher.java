package com.preemptive.dasho;

import com.preemptive.dasho.LogPrintStream;
import com.preemptive.dasho.SeverityMessage;
import com.preemptive.dasho.UnsupportedFormatException;
import java.util.HashSet;
import java.util.Set;

public class LogDispatcher {
    private Set<SeverityMessage> listeners = new HashSet<SeverityMessage>();
    private LogPrintStream printStream = null;
    private static LogDispatcher instance;

    private LogDispatcher() {
    }

    public static synchronized LogDispatcher getInstance() {
        if (instance == null) {
            instance = new LogDispatcher();
        }
        return instance;
    }

    public synchronized void setPrintStream(LogPrintStream param1) {
        this.printStream = param1;
        this.listeners.clear();
    }

    public synchronized void addListener(UnsupportedFormatException param1) {
        block4: {
            block3: {
                if (this.listeners.contains(param1)) break block3;
                this.listeners.add(param1);
                if (this.printStream == null) break block4;
                this.printStream.printMessage(param1);
            }
            return;
        }
        System.out.println(param1.toString());
    }
}


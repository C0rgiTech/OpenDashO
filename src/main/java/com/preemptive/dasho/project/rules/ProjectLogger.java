package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.support.logging.LogAdapter;
import java.util.logging.Logger;

public final class ProjectLogger
extends Logger
implements LogAdapter {
    public ProjectLogger(String param1) {
        super(param1, null);
    }

    public void fine(String param1) {
        super.fine(param1);
    }

    public void info(String param1) {
        super.info(param1);
    }

    public void severe(String param1) {
        super.severe(param1);
    }

    public void warning(String param1) {
        super.warning(param1);
    }
}

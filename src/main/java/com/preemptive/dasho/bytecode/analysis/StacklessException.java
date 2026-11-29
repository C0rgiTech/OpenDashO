package com.preemptive.dasho.bytecode.analysis;

import com.preemptive.exception.DashOException;
import java.util.HashSet;
import java.util.Set;

public class StacklessException
extends DashOException {
    public StacklessException(String param1) {
        super(param1);
        this.stripStackTrace(this, new HashSet<Throwable>());
    }

    public StacklessException(String param1, Throwable param2) {
        super(param1, param2);
        this.stripStackTrace(this, new HashSet<Throwable>());
    }

    private final void stripStackTrace(Throwable param1, Set<Throwable> param2) {
        if (param1 == null) {
            return;
        }
        if (!param2.add(param1)) {
            return;
        }
        param1.setStackTrace(new StackTraceElement[0]);
        Throwable[] v3 = param1.getSuppressed();
        int v4 = v3.length;
        int v5 = 0;
        while (true) {
            if (v5 >= v4) {
                this.stripStackTrace(param1.getCause(), param2);
                return;
            }
            Throwable v6 = v3[v5];
            this.stripStackTrace(v6, param2);
            ++v5;
        }
    }
}

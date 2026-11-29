package com.preemptive.dasho.support.http.server;

import com.preemptive.dasho.bytecode.analysis.StacklessException;

public class NoOpToken
extends StacklessException {
    public NoOpToken(String param1) {
        super(param1);
    }

    public NoOpToken(String param1, Throwable param2) {
        super(param1, param2);
    }
}

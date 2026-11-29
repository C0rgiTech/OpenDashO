package com.preemptive.dasho;

import com.preemptive.dasho.LocalizedError;
import com.preemptive.dasho.Messages;

public final class DebugEnabledResponse
extends LocalizedError {
    public DebugEnabledResponse() {
        super("DebugEnabledResponse", Messages.DEBUG_ENABLED_RESPONSE);
    }

    public void injectCheck(InstrumentationGeneratorAdapter param1) {
        this.generateInjection();
    }
}


package com.preemptive.dasho.engine.protection;
import com.preemptive.dasho.bytecode.asm.InstrumentationGeneratorAdapter;


import com.preemptive.dasho.support.logging.LocalizedError;
import com.preemptive.dasho.support.logging.Messages;

public final class DebugEnabledResponse
extends LocalizedError {
    public DebugEnabledResponse() {
        super("DebugEnabledResponse", Messages.DEBUG_ENABLED_RESPONSE);
    }

    public void injectCheck(InstrumentationGeneratorAdapter param1) {
        this.generateInjection();
    }
}

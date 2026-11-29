package com.preemptive.dasho.engine.protection;

import com.preemptive.dasho.support.logging.LocalizedError;
import com.preemptive.dasho.support.logging.Messages;

public final class DebuggingResponse
extends LocalizedError {
    public DebuggingResponse() {
        super("DebuggingResponse", Messages.DEBUGGING_RESPONSE);
    }
}

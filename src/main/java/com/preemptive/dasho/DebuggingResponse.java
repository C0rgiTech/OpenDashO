package com.preemptive.dasho;

import com.preemptive.dasho.LocalizedError;
import com.preemptive.dasho.Messages;

public final class DebuggingResponse
extends LocalizedError {
    public DebuggingResponse() {
        super("DebuggingResponse", Messages.DEBUGGING_RESPONSE);
    }
}


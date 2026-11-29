package com.preemptive.dasho.support.logging;

import java.io.IOException;

public class MalformedChunkException
extends IOException {
    private static final long serialVersionUID = 2158560246948994524L;

    public MalformedChunkException() {
    }

    public MalformedChunkException(String param1) {
        super(param1);
    }
}

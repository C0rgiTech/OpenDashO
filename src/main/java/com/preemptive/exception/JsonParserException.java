package com.preemptive.exception;

import com.preemptive.exception.DashOError;

public class JsonParserException
extends DashOError {
    public JsonParserException(String param1) {
        super(param1);
    }

    public JsonParserException(String param1, Throwable param2) {
        super(param1, param2);
    }
}


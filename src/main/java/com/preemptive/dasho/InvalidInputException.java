package com.preemptive.dasho;

import com.preemptive.dasho.SeverityMessage;

public class InvalidInputException
extends SeverityMessage {
    public InvalidInputException(String param1) {
        super(2, param1);
    }
}


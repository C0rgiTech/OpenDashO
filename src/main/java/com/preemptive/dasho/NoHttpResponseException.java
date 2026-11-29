package com.preemptive.dasho;

import com.preemptive.dasho.ParseException;
import java.io.IOException;

public class NoHttpResponseException
extends IOException {
    private static final long serialVersionUID = -7658940387386078766L;

    public NoHttpResponseException(String param1) {
        super(ParseException.escapeNonPrintable(param1));
    }
}


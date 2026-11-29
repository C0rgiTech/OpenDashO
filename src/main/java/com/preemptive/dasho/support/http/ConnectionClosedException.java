package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.logging.ParseException;
import java.io.IOException;

public class ConnectionClosedException
extends IOException {
    private static final long serialVersionUID = 617550366255636674L;

    public ConnectionClosedException() {
        super("Connection is closed");
    }

    public ConnectionClosedException(String param1) {
        super(ParseException.escapeNonPrintable(param1));
    }

    public ConnectionClosedException(String param1, Object ... param2) {
        super(ParseException.escapeNonPrintable(String.format(param1, param2)));
    }
}

package com.preemptive.dasho.support.logging;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

public class MultipleIOException
extends IOException {
    private static final long serialVersionUID = 1L;
    private final List<? extends Throwable> exceptions;

    public MultipleIOException(List<? extends Throwable> param0) {
        super(String.format("%,d exceptions: %s", param0 == null ? 0 : param0.size(), param0), param0 == null ? null : (Throwable)param0.get(0));
        this.exceptions = param0 == null ? Collections.emptyList() : param0;
    }
}

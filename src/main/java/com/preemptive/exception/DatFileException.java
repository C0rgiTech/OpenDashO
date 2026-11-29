package com.preemptive.exception;

public class DatFileException
extends RuntimeException {
    public DatFileException(String param1) {
        super(param1);
    }

    public DatFileException(String param1, Throwable param2) {
        super(param1, param2);
    }
}


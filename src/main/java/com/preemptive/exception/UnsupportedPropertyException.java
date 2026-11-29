package com.preemptive.exception;

public class UnsupportedPropertyException
extends Exception {
    public String getDetailedMessage() {
        return this.getMessage() + " Found";
    }
}


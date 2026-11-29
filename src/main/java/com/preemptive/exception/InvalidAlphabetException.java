package com.preemptive.exception;

public class InvalidAlphabetException
extends RuntimeException {
    public final String alphabet;
    public final int position;

    public InvalidAlphabetException(String param1, int param2, String param3) {
        super("At index " + param2 + " : " + param3);
        this.alphabet = param1;
        this.position = param2;
    }
}


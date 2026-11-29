package com.preemptive.exception;

public class CustomEncryptionException
extends Exception {
    public CustomEncryptionException(String param1) {
        super("Custom Encryption: " + param1);
    }

    public CustomEncryptionException(String param1, Throwable param2) {
        super("Custom Encryption: " + param1, param2);
    }
}


package com.preemptive.dasho.support.logging;

public class UnsupportedDigestAlgorithmException
extends RuntimeException {
    private static final long serialVersionUID = 319558534317118022L;

    public UnsupportedDigestAlgorithmException() {
    }

    public UnsupportedDigestAlgorithmException(String param1) {
        super(param1);
    }
}

package com.preemptive.dasho.support.logging;

import java.nio.charset.CharacterCodingException;

public class MessageCharacterCodingException
extends CharacterCodingException {
    private static final long serialVersionUID = 6077207720446368695L;
    private final String detailMessage;

    public MessageCharacterCodingException(String param1) {
        this.detailMessage = param1;
    }

    @Override
    public String getMessage() {
        return this.detailMessage;
    }
}

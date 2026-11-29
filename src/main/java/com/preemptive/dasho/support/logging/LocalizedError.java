package com.preemptive.dasho.support.logging;

import com.preemptive.dasho.engine.strings.StringEncryptionTransform;
import java.util.Arrays;
import java.util.List;

public abstract class LocalizedError
extends StringEncryptionTransform {
    private Messages messages;

    public LocalizedError(String param1, Messages param2) {
        super(param1);
        this.messages = param2;
    }

    @Override
    public final List<Messages> getRelatedMessages() {
        return Arrays.asList(Messages.DEBUG_USED, this.messages);
    }
}

package com.preemptive.dasho;

import com.preemptive.dasho.Messages;
import com.preemptive.dasho.StringEncryptionTransform;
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


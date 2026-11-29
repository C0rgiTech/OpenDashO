package com.preemptive.dasho.engine.protection;

import com.preemptive.dasho.support.logging.Messages;
import com.preemptive.dasho.engine.strings.StringEncryptionTransform;
import java.util.Arrays;
import java.util.List;

public final class TamperResponseCheck
extends StringEncryptionTransform {
    public TamperResponseCheck() {
        super("TamperResponse");
    }

    @Override
    public final List<Messages> getRelatedMessages() {
        return Arrays.asList(Messages.TAMPER_USED, Messages.TAMPER_RESPONSE);
    }
}

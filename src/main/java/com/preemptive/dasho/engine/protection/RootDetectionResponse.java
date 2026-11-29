package com.preemptive.dasho.engine.protection;

import com.preemptive.dasho.support.logging.Messages;
import com.preemptive.dasho.engine.strings.StringEncryptionTransform;
import java.util.Arrays;
import java.util.List;

public final class RootDetectionResponse
extends StringEncryptionTransform {
    public RootDetectionResponse() {
        super("RootResponse");
    }

    @Override
    public void generateInjection() {
        if (!this.isStaticContext()) {
            this.visitVarInsnName(String.format(LOG_TAG_PREFIX, this.stringEncryptionClassName));
            return;
        }
        super.generateInjection();
    }

    @Override
    public final List<Messages> getRelatedMessages() {
        return Arrays.asList(Messages.ROOT_USED, Messages.ROOT_RESPONSE);
    }
}

package com.preemptive.dasho;

import com.preemptive.dasho.Messages;
import com.preemptive.dasho.StringEncryptionTransform;
import java.util.Arrays;
import java.util.List;

public class EmulatorDetectionResponse
extends StringEncryptionTransform {
    public EmulatorDetectionResponse() {
        super("EmulatorResponse");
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
        return Arrays.asList(Messages.EMULATOR_USED, Messages.EMULATOR_RESPONSE);
    }
}


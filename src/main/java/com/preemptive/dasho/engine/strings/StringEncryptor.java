package com.preemptive.dasho.engine.strings;

import com.preemptive.dasho.bytecode.instructions.InstructionBlockList;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.exception.CustomEncryptionException;

public interface StringEncryptor {
    public int processStringConstants(InstructionBlockList var1, int var2, LogPrintStream var3) throws CustomEncryptionException;
}

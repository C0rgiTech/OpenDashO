package com.preemptive.dasho;

import com.preemptive.dasho.InstructionBlockList;
import com.preemptive.dasho.LogPrintStream;
import com.preemptive.exception.CustomEncryptionException;

public interface StringEncryptor {
    public int processStringConstants(InstructionBlockList var1, int var2, LogPrintStream var3) throws CustomEncryptionException;
}


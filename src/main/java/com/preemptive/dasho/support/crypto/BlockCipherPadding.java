package com.preemptive.dasho.support.crypto;

import com.preemptive.dasho.support.logging.DashOException;
import java.security.SecureRandom;

public interface BlockCipherPadding {
    public void init(SecureRandom var1) throws IllegalArgumentException;

    public int addPadding(byte[] var1, int var2);

    public int padCount(byte[] var1) throws DashOException;
}

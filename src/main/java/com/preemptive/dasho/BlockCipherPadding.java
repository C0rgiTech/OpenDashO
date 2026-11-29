package com.preemptive.dasho;

import com.preemptive.dasho.DashOException;
import java.security.SecureRandom;

public interface BlockCipherPadding {
    public void init(SecureRandom var1) throws IllegalArgumentException;

    public int addPadding(byte[] var1, int var2);

    public int padCount(byte[] var1) throws DashOException;
}


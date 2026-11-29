package com.preemptive.dasho;

import com.preemptive.dasho.BlockCipherPadding;
import com.preemptive.dasho.DashOException;
import java.security.SecureRandom;

public class Pkcs7Padding
implements BlockCipherPadding {
    public void init(SecureRandom param1) throws IllegalArgumentException {
    }

    public int addPadding(byte[] param1, int param2) {
        byte v3 = (byte)(param1.length - param2);
        while (param2 < param1.length) {
            param1[param2] = v3;
            ++param2;
        }
        return v3;
    }

    public int padCount(byte[] param1) throws DashOException {
        int v2 = param1[param1.length - 1] & 0xFF;
        if (v2 > param1.length) throw new DashOException("pad block corrupted");
        if (v2 == 0) {
            throw new DashOException("pad block corrupted");
        }
        int v3 = 1;
        while (v3 <= v2) {
            if (param1[param1.length - v3] != v2) {
                throw new DashOException("pad block corrupted");
            }
            ++v3;
        }
        return v2;
    }
}


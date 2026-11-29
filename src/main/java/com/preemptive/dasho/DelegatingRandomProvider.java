package com.preemptive.dasho;

import com.preemptive.dasho.ByteChunk;
import java.security.SecureRandom;

public class DelegatingRandomProvider
implements ByteChunk {
    private SecureRandom secureRandom;
    private ByteChunk delegate;

    public SecureRandom getSecureRandom() {
        return this.secureRandom;
    }

    public ByteChunk getDelegate() {
        return this.delegate;
    }
}


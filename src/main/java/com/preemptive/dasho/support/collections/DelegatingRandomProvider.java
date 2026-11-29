package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.support.io.ByteChunk;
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

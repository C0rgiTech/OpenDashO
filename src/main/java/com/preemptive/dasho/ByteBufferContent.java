package com.preemptive.dasho;

import com.preemptive.dasho.ByteBufferUtil;
import com.preemptive.dasho.ByteRangeCopier;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;

public class ByteBufferContent
implements ByteRangeCopier {
    private final ByteBuffer buffer;
    private boolean direct = false;

    public ByteBufferContent(ByteBuffer param1) {
        this.buffer = param1.asReadOnlyBuffer();
    }

    @Override
    public void close() throws IOException {
        this.direct = true;
    }

    @Override
    public void writeRangeTo(OutputStream param1, long param2, long param4) throws IOException {
        if (param2 > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Unsupported skipTo " + param2 + " > " + Integer.MAX_VALUE);
        }
        if (param4 <= Integer.MAX_VALUE) {
            ByteBuffer v6 = this.buffer.slice();
            v6.position((int)param2);
            v6.limit(Math.addExact((int)param2, (int)param4));
            ByteBufferUtil.writeTo(v6, param1);
            return;
        }
        throw new IllegalArgumentException("Unsupported length " + param2 + " > " + Integer.MAX_VALUE);
    }
}


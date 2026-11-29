package com.preemptive.dasho;

import com.preemptive.dasho.ByteBufferContent;
import com.preemptive.dasho.ByteRangeCopier;
import com.preemptive.dasho.ByteRangeWriter;
import com.preemptive.dasho.FileRegionReader;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.Resource;
import com.preemptive.dasho.ResourceLoader;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.ReadableByteChannel;
import java.nio.channels.SeekableByteChannel;
import java.util.Objects;

public class ContentSourceFactory {
    private static final Logger LOG = ResourceLoader.getLogger(ContentSourceFactory.class);

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static ByteRangeCopier asSource(Resource param0) {
        Objects.requireNonNull(param0, "HttpContent");
        ByteBuffer v1 = param0.getIndirectBuffer();
        if (v1 == null) {
            v1 = param0.getMappedBuffer();
        }
        if (v1 != null) {
            return new ByteBufferContent(v1);
        }
        try {
            ReadableByteChannel v22 = param0.getReadableByteChannel();
            if (v22 == null) {
                return new ByteRangeWriter(() -> param0.getInputStream());
            }
            if (v22 instanceof SeekableByteChannel) {
                SeekableByteChannel v3 = (SeekableByteChannel)v22;
                return new FileRegionReader(v3, () -> (SeekableByteChannel)param0.getReadableByteChannel());
            }
            if (LOG.isDebugEnabled()) {
                LOG.debug("Skipping non-SeekableByteChannel option " + v22 + " from content " + param0, new Object[0]);
            }
        }
        catch (IOException v22) {
            if (!LOG.isDebugEnabled()) {
                return new ByteRangeWriter(() -> param0.getInputStream());
            }
            LOG.debugThrowableMessage("Skipping ReadableByteChannel option", v22);
        }
        return new ByteRangeWriter(() -> param0.getInputStream());
    }
}


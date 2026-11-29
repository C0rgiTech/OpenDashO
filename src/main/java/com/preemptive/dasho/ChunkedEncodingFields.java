package com.preemptive.dasho;

import com.preemptive.dasho.AbstractElement;
import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.ContentLengthStrategy;
import com.preemptive.dasho.HttpProtocolVersion;
import com.preemptive.dasho.ParseException;
import com.preemptive.dasho.ResourceArchive;

public class ChunkedEncodingFields
implements ContentLengthStrategy {
    public static final ChunkedEncodingFields INSTANCE = new ChunkedEncodingFields();
    private final int maxChunkSize;

    public ChunkedEncodingFields(int param1) {
        this.maxChunkSize = param1;
    }

    public ChunkedEncodingFields() {
        this(-1);
    }

    @Override
    public long parseTransferEncoding(ResourceArchive param1) throws ParseException {
        ArgumentAssertions.checkNotNull(param1, "HTTP message");
        AttributeValue v2 = param1.getFirstHeader("Transfer-Encoding");
        if (v2 != null) {
            String v3 = v2.getValue();
            if ("chunked".equalsIgnoreCase(v3)) {
                if (!param1.getProtocolVersion().isCompatibleWith(HttpProtocolVersion.HTTP_1_0)) return -2L;
                throw new AbstractElement("Chunked transfer encoding not allowed for " + param1.getProtocolVersion());
            }
            if (!"identity".equalsIgnoreCase(v3)) throw new AbstractElement("Unsupported transfer encoding: " + v3);
            return -1L;
        }
        AttributeValue v3 = param1.getFirstHeader("Content-Length");
        if (v3 == null) return this.maxChunkSize;
        String v4 = v3.getValue();
        try {
            long v5 = Long.parseLong(v4);
            if (v5 >= 0L) return v5;
            throw new AbstractElement("Negative content length: " + v4);
        }
        catch (NumberFormatException numberFormatException) {
            throw new AbstractElement("Invalid content length: " + v4);
        }
    }
}


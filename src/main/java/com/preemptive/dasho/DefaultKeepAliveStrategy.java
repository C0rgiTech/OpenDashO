package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.ContentLengthReader;
import com.preemptive.dasho.HeaderElementIterator;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpResponse;
import com.preemptive.dasho.NamedItemRegistry;

public class DefaultKeepAliveStrategy
implements ContentLengthReader {
    public static final DefaultKeepAliveStrategy INSTANCE = new DefaultKeepAliveStrategy();

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public long getKeepAliveDuration(HttpResponse param1, HttpContext param2) {
        String v5;
        NamedItemRegistry v4;
        String v6;
        ArgumentAssertions.checkNotNull(param1, "HTTP response");
        HeaderElementIterator v3 = new HeaderElementIterator(param1.getProtocolVersionByName("Keep-Alive"));
        do {
            if (!v3.hasNext()) {
                return -1L;
            }
            v4 = v3.nextHeader();
            v5 = v4.getName();
        } while ((v6 = v4.getDescription()) == null || !v5.equalsIgnoreCase("timeout"));
        return Long.parseLong(v6) * 1000L;
    }
}


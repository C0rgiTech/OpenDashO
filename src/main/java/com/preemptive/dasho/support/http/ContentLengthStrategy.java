package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.logging.ParseException;

public interface ContentLengthStrategy {
    public long parseTransferEncoding(ResourceArchive var1) throws ParseException;
}

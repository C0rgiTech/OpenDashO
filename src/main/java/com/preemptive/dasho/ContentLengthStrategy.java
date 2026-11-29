package com.preemptive.dasho;

import com.preemptive.dasho.ParseException;
import com.preemptive.dasho.ResourceArchive;

public interface ContentLengthStrategy {
    public long parseTransferEncoding(ResourceArchive var1) throws ParseException;
}


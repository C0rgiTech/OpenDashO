package com.preemptive.dasho;

import com.preemptive.dasho.MessageConstraints;
import com.preemptive.dasho.MessageReader;
import com.preemptive.dasho.ResourceArchive;
import com.preemptive.dasho.SessionInputBuffer;

public interface MessageReaderFactory<T extends ResourceArchive> {
    public MessageReader<T> create(SessionInputBuffer var1, MessageConstraints var2);
}


package com.preemptive.dasho.support.http;


public interface MessageReaderFactory<T extends ResourceArchive> {
    public MessageReader<T> create(SessionInputBuffer var1, MessageConstraints var2);
}

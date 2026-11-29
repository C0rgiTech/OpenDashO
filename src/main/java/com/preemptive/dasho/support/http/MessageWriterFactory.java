package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.io.BytecodeSink;

public interface MessageWriterFactory<T extends ResourceArchive> {
    public MessageWriter<T> createWriter(BytecodeSink var1);
}

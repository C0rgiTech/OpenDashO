package com.preemptive.dasho;

import com.preemptive.dasho.BytecodeSink;
import com.preemptive.dasho.MessageWriter;
import com.preemptive.dasho.ResourceArchive;

public interface MessageWriterFactory<T extends ResourceArchive> {
    public MessageWriter<T> createWriter(BytecodeSink var1);
}


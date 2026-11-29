package com.preemptive.dasho;

import com.preemptive.dasho.CloseableBuffer;
import com.preemptive.dasho.MessageHandlingConfig;

public interface RecordCreator<T, C extends CloseableBuffer> {
    public C createClient(T var1, MessageHandlingConfig var2);
}


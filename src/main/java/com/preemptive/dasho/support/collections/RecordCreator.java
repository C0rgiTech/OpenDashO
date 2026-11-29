package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.support.io.CloseableBuffer;
import com.preemptive.dasho.project.rules.MessageHandlingConfig;

public interface RecordCreator<T, C extends CloseableBuffer> {
    public C createClient(T var1, MessageHandlingConfig var2);
}

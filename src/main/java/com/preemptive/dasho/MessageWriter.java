package com.preemptive.dasho;

import com.preemptive.dasho.ParseException;
import com.preemptive.dasho.ResourceArchive;
import java.io.IOException;

public interface MessageWriter<T extends ResourceArchive> {
    public void writeMessage(T var1) throws IOException, ParseException;
}


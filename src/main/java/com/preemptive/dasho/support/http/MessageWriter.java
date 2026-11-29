package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.logging.ParseException;
import java.io.IOException;

public interface MessageWriter<T extends ResourceArchive> {
    public void writeMessage(T var1) throws IOException, ParseException;
}

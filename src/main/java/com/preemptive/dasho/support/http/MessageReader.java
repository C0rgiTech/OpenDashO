package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.logging.ParseException;
import java.io.IOException;

public interface MessageReader<T extends ResourceArchive> {
    public T getCurrentState() throws IOException, ParseException;
}

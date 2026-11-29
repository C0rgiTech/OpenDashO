package com.preemptive.dasho;

import com.preemptive.dasho.ParseException;
import com.preemptive.dasho.ResourceArchive;
import java.io.IOException;

public interface MessageReader<T extends ResourceArchive> {
    public T getCurrentState() throws IOException, ParseException;
}


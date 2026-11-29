package com.preemptive.dasho.support.io;

import java.io.IOException;

public interface OutputStreamFactory {
    public RelayOutputStream createOutputStream() throws IOException;
}

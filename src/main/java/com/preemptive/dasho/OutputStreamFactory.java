package com.preemptive.dasho;

import com.preemptive.dasho.RelayOutputStream;
import java.io.IOException;

public interface OutputStreamFactory {
    public RelayOutputStream createOutputStream() throws IOException;
}


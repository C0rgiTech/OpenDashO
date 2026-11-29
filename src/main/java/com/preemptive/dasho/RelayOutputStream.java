package com.preemptive.dasho;

import java.io.IOException;
import java.io.OutputStream;

public abstract class RelayOutputStream
extends OutputStream {
    public abstract void writeTo(OutputStream var1) throws IOException;
}


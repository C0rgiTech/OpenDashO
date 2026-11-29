package com.preemptive.dasho;

import java.util.Iterator;

public interface StringIterator
extends Iterator<Object> {
    @Override
    public boolean hasNext();

    public String nextString();
}


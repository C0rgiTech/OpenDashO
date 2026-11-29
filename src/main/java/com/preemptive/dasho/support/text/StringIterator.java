package com.preemptive.dasho.support.text;

import java.util.Iterator;

public interface StringIterator
extends Iterator<Object> {
    @Override
    public boolean hasNext();

    public String nextString();
}

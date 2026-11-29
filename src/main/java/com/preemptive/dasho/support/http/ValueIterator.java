package com.preemptive.dasho.support.http;

import java.util.Iterator;

public interface ValueIterator
extends Iterator<Object> {
    @Override
    public boolean hasNext();

    public NamedItemRegistry nextHeader();
}

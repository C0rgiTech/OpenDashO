package com.preemptive.dasho.support.http;

import java.util.Iterator;

public interface AttributeIterator
extends Iterator<Object> {
    @Override
    public boolean hasNext();

    public AttributeValue nextHeader();
}

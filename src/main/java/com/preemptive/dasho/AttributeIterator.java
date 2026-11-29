package com.preemptive.dasho;

import com.preemptive.dasho.AttributeValue;
import java.util.Iterator;

public interface AttributeIterator
extends Iterator<Object> {
    @Override
    public boolean hasNext();

    public AttributeValue nextHeader();
}


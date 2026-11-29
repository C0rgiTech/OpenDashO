package com.preemptive.dasho;

import com.preemptive.dasho.NamedItemRegistry;
import java.util.Iterator;

public interface ValueIterator
extends Iterator<Object> {
    @Override
    public boolean hasNext();

    public NamedItemRegistry nextHeader();
}


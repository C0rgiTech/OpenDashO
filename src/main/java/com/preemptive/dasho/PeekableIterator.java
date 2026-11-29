package com.preemptive.dasho;

import java.util.Iterator;

public interface PeekableIterator<E>
extends Iterator<E> {
    public E peek();

    @Override
    public E next();

    @Override
    public void remove();
}


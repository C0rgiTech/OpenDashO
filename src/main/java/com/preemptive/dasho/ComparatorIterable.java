package com.preemptive.dasho;

import java.util.Comparator;
import java.util.Iterator;

public interface ComparatorIterable<T>
extends Iterable<T> {
    public Comparator<? super T> comparator();

    @Override
    public Iterator<T> iterator();
}


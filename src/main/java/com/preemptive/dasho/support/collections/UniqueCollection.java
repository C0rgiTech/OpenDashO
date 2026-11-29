package com.preemptive.dasho.support.collections;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public interface UniqueCollection<E>
extends Collection<E> {
    @Override
    public int size();

    @Override
    public boolean add(E var1);

    @Override
    public boolean remove(@NullableDecl Object var1);

    public Set<E> asSet();

    @Override
    public boolean equals(@NullableDecl Object var1);

    @Override
    public int hashCode();

    public String toString();

    @Override
    public Iterator<E> iterator();

    @Override
    public boolean contains(@NullableDecl Object var1);

    @Override
    public boolean containsAll(Collection<?> var1);

    @Override
    public boolean removeAll(Collection<?> var1);

    @Override
    public boolean retainAll(Collection<?> var1);
}

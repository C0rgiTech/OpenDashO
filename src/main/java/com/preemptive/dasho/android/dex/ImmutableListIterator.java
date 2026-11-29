package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.support.collections.UnmodifiableIterator;
import java.util.ListIterator;

public abstract class ImmutableListIterator<E>
extends UnmodifiableIterator<E>
implements ListIterator<E> {
    @Override
    @Deprecated
    public final void add(E param1) {
        throw new UnsupportedOperationException();
    }

    @Override
    @Deprecated
    public final void set(E param1) {
        throw new UnsupportedOperationException();
    }
}

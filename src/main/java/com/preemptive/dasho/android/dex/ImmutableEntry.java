package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.support.collections.Pair;

public final class ImmutableEntry<L, R>
extends Pair<L, R> {
    public static final ImmutableEntry<?, ?>[] EMPTY_ARRAY = new ImmutableEntry[0];
    private static final ImmutableEntry NULL_ENTRY = ImmutableEntry.createEntry(null, null);
    private static final long serialVersionUID = 4954918890077093841L;
    public final L key;
    public final R value;

    public static <L, R> ImmutableEntry<L, R> createEntry(L param0, R param1) {
        return new ImmutableEntry<L, R>(param0, param1);
    }

    public ImmutableEntry(L param1, R param2) {
        this.key = param1;
        this.value = param2;
    }

    @Override
    public L getLeft() {
        return this.key;
    }

    @Override
    public R getRight() {
        return this.value;
    }

    @Override
    public R setValue(R param1) {
        throw new UnsupportedOperationException();
    }
}

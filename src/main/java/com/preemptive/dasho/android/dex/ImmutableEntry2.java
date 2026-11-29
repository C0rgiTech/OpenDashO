package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.support.collections.MapEntryPair;
import java.io.Serializable;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public class ImmutableEntry2<K, V>
extends MapEntryPair<K, V>
implements Serializable {
    @NullableDecl
    public final K key;
    @NullableDecl
    public final V value;
    private static final long serialVersionUID = 0L;

    public ImmutableEntry2(@NullableDecl K param1, @NullableDecl V param2) {
        this.key = param1;
        this.value = param2;
    }

    @Override
    @NullableDecl
    public final K getKey() {
        return this.key;
    }

    @Override
    @NullableDecl
    public final V getValue() {
        return this.value;
    }

    @Override
    public final V setValue(V param1) {
        throw new UnsupportedOperationException();
    }
}

package com.preemptive.dasho.support.collections;

import java.util.Map;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public interface NullableMap<K, V>
extends Map<K, V> {
    @Override
    @NullableDecl
    public V put(@NullableDecl K var1, @NullableDecl V var2);

    @Override
    public void putAll(Map<? extends K, ? extends V> var1);
}

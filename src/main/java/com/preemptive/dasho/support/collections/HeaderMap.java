package com.preemptive.dasho.support.collections;

import java.nio.ByteBuffer;
import java.util.Collections;
import java.util.Set;

public interface HeaderMap<V> {
    public boolean put(String var1, V var2);

    public boolean contains(V var1);

    public V getField(String var1);

    public V getFirst(String var1);

    public V getSubstring(String var1, int var2, int var3);

    public V getSubsequence(String var1, int var2, int var3);

    public V readFromBuffer(ByteBuffer var1, int var2, int var3);

    public Set<String> keySet();

    public boolean isEmpty();

    public void clear();

    public static <T> HeaderMap<T> create(final boolean param0) {
        return new HeaderMap<T>(){

            public boolean put(String param1, Object param2) {
                return false;
            }

            @Override
            public boolean contains(Object param1) {
                return false;
            }

            @Override
            public T getField(String param1) {
                return null;
            }

            @Override
            public T getFirst(String param1) {
                return null;
            }

            @Override
            public T getSubstring(String param1, int param2, int param3) {
                return null;
            }

            @Override
            public T getSubsequence(String param1, int param2, int param3) {
                return null;
            }

            @Override
            public T readFromBuffer(ByteBuffer param1, int param2, int param3) {
                return null;
            }

            @Override
            public Set<String> keySet() {
                return Collections.emptySet();
            }

            @Override
            public boolean isEmpty() {
                return true;
            }

            @Override
            public void clear() {
            }
        };
    }
}

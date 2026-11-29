package com.preemptive.dasho;

import com.preemptive.dasho.CollectionUtils;
import com.preemptive.dasho.Function;
import com.preemptive.dasho.ImmutableEntry2;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public final class CollectionFactory {
    public static <K> Function<Map.Entry<K, ?>, K> newComparator() {
        return (Function<Map.Entry<K, ?>, K>)(Function<?, ?>)EntryConverter.KEY;
    }

    public static <V> Function<Map.Entry<?, V>, V> newReverseComparator() {
        return (Function<Map.Entry<?, V>, V>)(Function<?, ?>)EntryConverter.VALUE;
    }

    public static <K, V> HashMap<K, V> newHashMap() {
        return new HashMap();
    }

    public static <K, V> LinkedHashMap<K, V> newLinkedHashMap() {
        return new LinkedHashMap();
    }

    public static <K, V> Map.Entry<K, V> mapEntry(@NullableDecl K param0, @NullableDecl V param1) {
        return new ImmutableEntry2<K, V>(param0, param1);
    }

    public static boolean containsValue(Map<?, ?> param0, Object param1) {
        if (param0 == param1) {
            return true;
        }
        if (!(param1 instanceof Map)) {
            return false;
        }
        Map v2 = (Map)param1;
        return param0.entrySet().equals(v2.entrySet());
    }

    public static String joinKeys(Map<?, ?> param0) {
        StringBuilder v1 = CollectionUtils.newBuilder(param0.size()).append('{');
        boolean v2 = true;
        for (Map.Entry<?, ?> v4 : param0.entrySet()) {
            if (!v2) {
                v1.append(", ");
            }
            v2 = false;
            v1.append(v4.getKey()).append('=').append(v4.getValue());
        }
        return v1.append('}').toString();
    }

    @NullableDecl
    public static <K> K getValue(@NullableDecl Map.Entry<K, ?> param0) {
        return param0 == null ? null : (K)param0.getKey();
    }

    private static enum EntryConverter implements Function<Map.Entry<?, ?>, Object>
    {
        KEY{

            @NullableDecl
            public Object apply(Map.Entry<?, ?> param1) {
                return param1.getKey();
            }
        }
        ,
        VALUE{

            @NullableDecl
            public Object apply(Map.Entry<?, ?> param1) {
                return param1.getValue();
            }
        };

        private EntryConverter() {
        }

        private /* synthetic */ EntryConverter(String param1, int param2) {
            this();
        }
    }
}


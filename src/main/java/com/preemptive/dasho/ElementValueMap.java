package com.preemptive.dasho;

import com.preemptive.dasho.CollectionFactory;
import com.preemptive.dasho.MutableDexPool;
import com.preemptive.dasho.NameIndex;
import com.preemptive.dasho.NonNull;
import java.util.Map;

public class ElementValueMap<Key, Value>
implements NameIndex {
    @NonNull
    public final MutableDexPool owner;
    @NonNull
    public final Map<Key, Value> values = CollectionFactory.newLinkedHashMap();
    private int cachedSize = -1;

    public ElementValueMap(@NonNull MutableDexPool param1) {
        this.owner = param1;
    }

    public int size() {
        return this.values.size();
    }
}


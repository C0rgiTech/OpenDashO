package com.preemptive.dasho;

import com.preemptive.dasho.ElementValueMap;
import com.preemptive.dasho.IndexSection;
import com.preemptive.dasho.MessageException;
import com.preemptive.dasho.MutableDexPool;
import com.preemptive.dasho.NonNull;
import java.util.Collection;
import java.util.Map;

public abstract class MemberCollectionMap<Key>
extends ElementValueMap<Key, Integer>
implements IndexSection<Key> {
    public MemberCollectionMap(@NonNull MutableDexPool param1) {
        super(param1);
    }

    @Override
    @NonNull
    public Collection<? extends Map.Entry<? extends Key, Integer>> getMapperEntries() {
        return this.values.entrySet();
    }

    @Override
    public int indexOf(@NonNull Key param1) {
        Integer v2 = (Integer)this.values.get(param1);
        if (v2 == null) {
            throw new MessageException("Item not found.: %s", this.describeKey(param1));
        }
        return v2;
    }

    @NonNull
    public String describeKey(@NonNull Key param1) {
        return param1.toString();
    }
}


package com.preemptive.dasho;

import com.preemptive.dasho.KeyIndexLookup;
import com.preemptive.dasho.MemberLookupMap;
import com.preemptive.dasho.MutableDexPool;
import com.preemptive.dasho.NonNull;
import javax.annotation.Nullable;

public abstract class KeyIndexConverter<Key>
extends MemberLookupMap<Key>
implements KeyIndexLookup<Key> {
    public KeyIndexConverter(@NonNull MutableDexPool param1) {
        super(param1);
    }

    @Override
    public int getItemIndex(@Nullable Key param1) {
        if (param1 == null) {
            return 0;
        }
        return this.getIndex(param1);
    }
}


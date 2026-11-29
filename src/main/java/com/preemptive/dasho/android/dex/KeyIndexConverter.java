package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.annotations.NonNull;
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

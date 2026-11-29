package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.support.collections.ElementValueMap;
import com.preemptive.dasho.support.logging.MessageException;
import com.preemptive.dasho.engine.rename.NameIndex;
import com.preemptive.dasho.annotations.NonNull;
import java.util.Collection;
import java.util.Map;
import javax.annotation.Nullable;

public abstract class StringIndexMap
extends ElementValueMap<String, Integer>
implements KeyOffsetLookup<CharSequence>,
NameIndex {
    public StringIndexMap(@NonNull MutableDexPool param1) {
        super(param1);
    }

    @Override
    @NonNull
    public Collection<Map.Entry<String, Integer>> getMapperEntries() {
        return this.values.entrySet();
    }

    public int getIndex(@NonNull CharSequence param1) {
        Integer v2 = (Integer)this.values.get(param1.toString());
        if (v2 == null) {
            throw new MessageException("Item not found.: %s", param1.toString());
        }
        return v2;
    }

    public int getIndexOrNegative(@Nullable CharSequence param1) {
        if (param1 == null) {
            return -1;
        }
        return this.getIndex(param1);
    }
}

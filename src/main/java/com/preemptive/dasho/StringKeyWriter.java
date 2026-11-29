package com.preemptive.dasho;

import com.preemptive.dasho.MessageException;
import com.preemptive.dasho.MutableDexPool;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.StringIndexMap;
import com.preemptive.dasho.StringPoolIndexer;
import com.preemptive.dasho.TypeName;
import javax.annotation.Nullable;

public class StringKeyWriter
extends StringIndexMap
implements StringPoolIndexer<CharSequence, TypeName> {
    public StringKeyWriter(@NonNull MutableDexPool param1) {
        super(param1);
    }

    public void writeChars(@NonNull CharSequence param1) {
        this.values.put(param1.toString(), 0);
    }

    public void writeKey(@Nullable CharSequence param1) {
        if (param1 != null) {
            this.writeChars(param1);
        }
    }

    @Override
    public int getStringIndex(@NonNull TypeName param1) {
        Integer v2 = (Integer)this.values.get(param1.toString());
        if (v2 == null) {
            throw new MessageException("Item not found.: %s", param1.toString());
        }
        return v2;
    }

    @Override
    public boolean isOverflowed() {
        return this.values.size() > 65536;
    }
    @Override
    public int getItemOffset(CharSequence param1) {
        return this.getIndex(param1);
    }

    @Override
    public int indexOf(CharSequence param1) {
        return this.getIndexOrNegative(param1);
    }

}


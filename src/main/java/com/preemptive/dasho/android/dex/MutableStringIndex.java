package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.annotations.NonNull;
import javax.annotation.Nullable;

public class MutableStringIndex
extends StringIndexMap
implements TypeKeyRegistry<CharSequence, CharSequence, PackageName> {
    public MutableStringIndex(@NonNull MutableDexPool param1) {
        super(param1);
    }

    @Override
    public int indexOf(@NonNull CharSequence param1) {
        return this.getIndex(param1);
    }

    public void add(@NonNull CharSequence param1) {
        String v2 = param1.toString();
        Integer v3 = this.values.put(v2, 0);
        if (v3 == null) {
            ((StringKeyWriter)this.owner.stringPool).writeChars(v2);
        }
    }

    public void addIfNotNull(@Nullable CharSequence param1) {
        if (param1 != null) {
            this.add(param1);
        }
    }

    @Override
    public int getTypeId(@NonNull PackageName param1) {
        return this.getIndex(param1.getName());
    }

    @NonNull
    public CharSequence normalize(@NonNull CharSequence param1) {
        return param1;
    }

    @Override
    @NonNull
    public CharSequence getNameKey(@NonNull CharSequence param1) {
        return param1;
    }

    @Override
    public int getItemOffset(@Nullable CharSequence param1) {
        return this.getIndex(param1);
    }
}

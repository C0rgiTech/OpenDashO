package com.preemptive.dasho;

import com.preemptive.dasho.KeyIndexLookup;
import com.preemptive.dasho.NonNull;
import java.util.Collection;
import javax.annotation.Nullable;

public interface TypeMultimap<TypeKey, TypeListKey>
extends KeyIndexLookup<TypeListKey> {
    @Override
    public int getItemIndex(@Nullable TypeListKey var1);

    @NonNull
    public Collection<? extends TypeKey> getCollection(@Nullable TypeListKey var1);
}


package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.annotations.NonNull;

public interface StringPoolIndexer<StringKey, StringRef extends TypeName>
extends KeyOffsetLookup<StringKey> {
    public int getStringIndex(@NonNull StringRef var1);

    public boolean isOverflowed();
}

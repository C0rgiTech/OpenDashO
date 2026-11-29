package com.preemptive.dasho;

import com.preemptive.dasho.KeyOffsetLookup;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.TypeName;

public interface StringPoolIndexer<StringKey, StringRef extends TypeName>
extends KeyOffsetLookup<StringKey> {
    public int getStringIndex(@NonNull StringRef var1);

    public boolean isOverflowed();
}


package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.collections.PriorityValue;

public class PooledTypeEntry
extends AbstractSortableItem {
    @NonNull
    private final DexFileReader typePool;
    public final int nameIndex;
    @NonNull
    public final PriorityValue typeEntry;

    public PooledTypeEntry(@NonNull DexFileReader param1, @NonNull DexInstructionReader param2) {
        this.typePool = param1;
        this.nameIndex = param2.readShort();
        this.typeEntry = EncodedValueReader.readEncodedValue(param1, param2);
    }

    @Override
    @NonNull
    public String getName() {
        return (String)this.typePool.getFieldIds().get(this.nameIndex);
    }

    @Override
    @NonNull
    public PriorityValue getType() {
        return this.typeEntry;
    }
}

package com.preemptive.dasho;

import com.preemptive.dasho.AbstractSortableItem;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.DexInstructionReader;
import com.preemptive.dasho.EncodedValueReader;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PriorityValue;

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


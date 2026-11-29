package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.support.collections.AbstractIterator;
import com.preemptive.dasho.android.dex.DexBuffer2;
import com.preemptive.dasho.android.dex.DexInstructionReader;
import com.preemptive.dasho.annotations.NonNull;
import java.util.Iterator;
import javax.annotation.Nullable;

public abstract class PoolCursorIterator<T>
extends AbstractIterator<T>
implements Iterator<T> {
    @NonNull
    private final DexInstructionReader cursor;

    public PoolCursorIterator(@NonNull DexBuffer2 param1, int param2) {
        this.cursor = param1.sliceAt(param2);
    }

    @Nullable
    public abstract T readInstructionBridge(@NonNull DexInstructionReader var1);

    @Override
    public T computeNext() {
        return this.readInstructionBridge(this.cursor);
    }
}

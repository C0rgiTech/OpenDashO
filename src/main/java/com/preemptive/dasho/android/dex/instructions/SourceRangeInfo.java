package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.android.dex.AttributeContainer2;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.Opcode;
import com.preemptive.dasho.bytecode.model.SourcePosition;
import java.util.List;
import javax.annotation.Nullable;

public abstract class SourceRangeInfo
extends AbstractInstruction
implements DexSection {
    @Nullable
    public AttributeContainer2 startPosition;

    public SourceRangeInfo(@NonNull Opcode param1) {
        super(param1);
    }

    @NonNull
    public AttributeContainer2 getStartPosition() {
        if (this.startPosition == null) {
            throw new IllegalStateException("The referrer has not been set yet");
        }
        return this.startPosition;
    }

    @NonNull
    public abstract List<? extends SourcePosition> getItems();
}

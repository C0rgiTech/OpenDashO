package com.preemptive.dasho;

import com.preemptive.dasho.AbstractInstruction;
import com.preemptive.dasho.AttributeContainer2;
import com.preemptive.dasho.DexSection;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;
import com.preemptive.dasho.SourcePosition;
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


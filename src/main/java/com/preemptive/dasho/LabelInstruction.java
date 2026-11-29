package com.preemptive.dasho;

import com.preemptive.dasho.AttributeContainer2;
import com.preemptive.dasho.DebugItem;
import com.preemptive.dasho.NonNull;

public class LabelInstruction
extends DebugItem {
    public int getOffset() {
        return this.getLocation().getKey();
    }

    @NonNull
    public AttributeContainer2 getLocation() {
        if (this.ownerMethod == null) {
            throw new IllegalStateException("Cannot get the location of a label that hasn't been placed yet.");
        }
        return this.ownerMethod;
    }
}


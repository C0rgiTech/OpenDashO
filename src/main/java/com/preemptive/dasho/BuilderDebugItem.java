package com.preemptive.dasho;

import com.preemptive.dasho.DebugItem;
import com.preemptive.dasho.DebugItem2;

public abstract class BuilderDebugItem
extends DebugItem
implements DebugItem2 {
    @Override
    public int getCodeAddress() {
        if (this.ownerMethod == null) {
            throw new IllegalStateException("Cannot get the address of a BuilderDebugItem that isn't associated with a method.");
        }
        return this.ownerMethod.getKey();
    }
}


package com.preemptive.dasho.android.dex;

import javax.annotation.Nullable;

public abstract class DebugItem {
    @Nullable
    public AttributeContainer2 ownerMethod;

    public boolean hasOwnerMethod() {
        if (this.ownerMethod == null) return false;
        return true;
    }

    public void setOwnerMethod(AttributeContainer2 param1) {
        this.ownerMethod = param1;
    }
}

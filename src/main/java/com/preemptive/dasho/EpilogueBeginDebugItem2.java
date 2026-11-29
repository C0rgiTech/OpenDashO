package com.preemptive.dasho;

import com.preemptive.dasho.ArrayPayloadInstruction2;
import com.preemptive.dasho.BuilderDebugItem;

public class EpilogueBeginDebugItem2
extends BuilderDebugItem
implements ArrayPayloadInstruction2 {
    @Override
    public int getDebugItemType() {
        return 8;
    }
}


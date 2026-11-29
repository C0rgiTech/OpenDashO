package com.preemptive.dasho;

import com.preemptive.dasho.AbstractFilteredNodeList;
import com.preemptive.dasho.LabelInstruction;

public class DuplicateLabelException
extends AbstractFilteredNodeList<LabelInstruction> {
    @Override
    public String getMessage() {
        return "Cannot add a label that is already placed.You must remove it from its current location first.";
    }
}


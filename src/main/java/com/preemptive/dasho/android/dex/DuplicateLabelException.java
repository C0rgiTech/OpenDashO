package com.preemptive.dasho.android.dex;


public class DuplicateLabelException
extends AbstractFilteredNodeList<LabelInstruction> {
    @Override
    public String getMessage() {
        return "Cannot add a label that is already placed.You must remove it from its current location first.";
    }
}

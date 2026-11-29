package com.preemptive.dasho.android.dex;


public class DuplicateDebugItemException
extends AbstractFilteredNodeList<BuilderDebugItem> {
    @Override
    public String getMessage() {
        return "Cannot add a debug item that has already been added to a method.You must remove it from its current location first.";
    }
}

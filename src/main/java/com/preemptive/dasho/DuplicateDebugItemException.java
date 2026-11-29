package com.preemptive.dasho;

import com.preemptive.dasho.AbstractFilteredNodeList;
import com.preemptive.dasho.BuilderDebugItem;

public class DuplicateDebugItemException
extends AbstractFilteredNodeList<BuilderDebugItem> {
    @Override
    public String getMessage() {
        return "Cannot add a debug item that has already been added to a method.You must remove it from its current location first.";
    }
}


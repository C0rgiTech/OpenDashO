package com.preemptive.dasho.support.io;

import com.preemptive.dasho.support.concurrent.ExecutionMode;

public enum ArchiveEntryType {
    CSV(ExecutionMode.ENGINE),
    JSON(ExecutionMode.ENGINE),
    YAML(ExecutionMode.GUI),
    XML(ExecutionMode.GUI),
    TEXT(ExecutionMode.GUI);

    public final ExecutionMode entryKind;

    private ArchiveEntryType(ExecutionMode param3) {
        this.entryKind = param3;
    }

    public final boolean isCompressed() {
        if (this.entryKind != ExecutionMode.ENGINE) return false;
        return true;
    }
}

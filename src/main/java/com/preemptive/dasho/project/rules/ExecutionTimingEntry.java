package com.preemptive.dasho.project.rules;

public final class ExecutionTimingEntry {
    public final String entryName;
    public final String ownerName;
    public final String memberDescriptor;
    public final int opcode;
    public final long startNanos;
    public final long elapsedNanos;

    public ExecutionTimingEntry(String param1, String param2, String param3, int param4, long param5, long param7) {
        this.entryName = param1;
        this.ownerName = param2;
        this.memberDescriptor = param3;
        this.opcode = param4;
        this.startNanos = param5;
        this.elapsedNanos = param7;
    }
}

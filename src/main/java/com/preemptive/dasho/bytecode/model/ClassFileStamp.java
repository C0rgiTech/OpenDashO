package com.preemptive.dasho.bytecode.model;

public final class ClassFileStamp {
    public final String className;
    public final String packageName;
    public final String sourceFile;
    public final String timestamp;
    public final String checksum;

    public ClassFileStamp(String param1, String param2, String param3, String param4, String param5) {
        this.className = param1;
        this.packageName = param2;
        this.sourceFile = param3;
        this.timestamp = param4;
        this.checksum = param5;
    }
}

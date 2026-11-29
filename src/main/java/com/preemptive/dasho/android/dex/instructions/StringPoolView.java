package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.android.dex.DexFileReader;

public class StringPoolView {
    private final DexFileReader stringPool;
    private final int startIndex;

    public StringPoolView(DexFileReader param1, int param2) {
        this.stringPool = param1;
        this.startIndex = param2;
    }

    public int getIndex() {
        return this.stringPool.getProtoIds().readUshort(this.startIndex + 0);
    }

    public int getCount() {
        return this.stringPool.getProtoIds().readSmallUint(this.startIndex + 4);
    }

    public int getOffset() {
        return this.stringPool.getProtoIds().readSmallUint(this.startIndex + 8);
    }
}

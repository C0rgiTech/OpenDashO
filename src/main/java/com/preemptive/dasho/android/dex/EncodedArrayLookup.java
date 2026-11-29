package com.preemptive.dasho.android.dex;

import java.util.List;

public interface EncodedArrayLookup<EncodedArrayKey, EncodedValue>
extends KeyIndexTable<EncodedArrayKey> {
    public List<? extends EncodedValue> collectDiagnostics(EncodedArrayKey var1);
}

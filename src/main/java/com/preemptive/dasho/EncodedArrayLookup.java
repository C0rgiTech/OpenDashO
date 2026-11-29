package com.preemptive.dasho;

import com.preemptive.dasho.KeyIndexTable;
import java.util.List;

public interface EncodedArrayLookup<EncodedArrayKey, EncodedValue>
extends KeyIndexTable<EncodedArrayKey> {
    public List<? extends EncodedValue> collectDiagnostics(EncodedArrayKey var1);
}


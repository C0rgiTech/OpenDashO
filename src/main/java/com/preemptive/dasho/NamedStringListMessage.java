package com.preemptive.dasho;

import com.preemptive.dasho.AbstractIndexedList;
import com.preemptive.dasho.BaseMethodProtoReference;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.ImmutableList;
import com.preemptive.dasho.NonNull;
import java.util.List;

public class NamedStringListMessage
extends BaseMethodProtoReference {
    @NonNull
    public final DexFileReader constantPool;
    private final int fieldOffset;

    public NamedStringListMessage(@NonNull DexFileReader param1, int param2) {
        this.constantPool = param1;
        this.fieldOffset = param2;
    }

    @NonNull
    public List<String> getQualifiers() {
        int v1 = this.constantPool.getTypeIds().readSmallUint(this.constantPool.getCallSiteOffsets().getOffset(this.fieldOffset) + 8);
        if (v1 > 0) {
            final int v2 = this.constantPool.getProtoIds().readSmallUint(v1 + 0);
            final int v3 = v1 + 4;
            return new AbstractIndexedList<String>(){

                @NonNull
                public String getStringAt(int param1) {
                    return (String)NamedStringListMessage.this.constantPool.getMethodIds().get(NamedStringListMessage.this.constantPool.getProtoIds().readUshort(v3 + 2 * param1));
                }

                @Override
                public int size() {
                    return v2;
                }

                @Override
                @NonNull
                public String getValue(int param1) {
                    return this.get(param1);
                }

            };
        }
        return ImmutableList.asList2();
    }

    @Override
    @NonNull
    public String getName() {
        return (String)this.constantPool.getMethodIds().get(this.constantPool.getTypeIds().readSmallUint(this.constantPool.getCallSiteOffsets().getOffset(this.fieldOffset) + 4));
    }
}


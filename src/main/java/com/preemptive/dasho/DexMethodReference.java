package com.preemptive.dasho;

import com.preemptive.dasho.AbstractIndexedList;
import com.preemptive.dasho.BaseMethodReference;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.ImmutableList;
import com.preemptive.dasho.NonNull;
import java.util.List;

public class DexMethodReference
extends BaseMethodReference {
    @NonNull
    public final DexFileReader dexBuffer;
    private final int protoOffset;
    private int cachedReturnTypeIndex;

    public DexMethodReference(@NonNull DexFileReader param1, int param2) {
        this.dexBuffer = param1;
        this.protoOffset = param2;
    }

    @Override
    @NonNull
    public String getDeclaringClass() {
        return (String)this.dexBuffer.getMethodIds().get(this.dexBuffer.getTypeIds().readUshort(this.dexBuffer.getMethodHandleOffsets().getOffset(this.protoOffset) + 0));
    }

    @Override
    @NonNull
    public String getArtifactId() {
        return (String)this.dexBuffer.getFieldIds().get(this.dexBuffer.getTypeIds().readSmallUint(this.dexBuffer.getMethodHandleOffsets().getOffset(this.protoOffset) + 4));
    }

    @NonNull
    public List<String> getParameterTypes() {
        int v1 = this.getReturnTypeIndex();
        int v2 = this.dexBuffer.getTypeIds().readSmallUint(v1 + 8);
        if (v2 > 0) {
            final int v3 = this.dexBuffer.getProtoIds().readSmallUint(v2 + 0);
            final int v4 = v2 + 4;
            return new AbstractIndexedList<String>(){

                @Override
                @NonNull
                public String get(int param1) {
                    return (String)DexMethodReference.this.dexBuffer.getMethodIds().get(DexMethodReference.this.dexBuffer.getProtoIds().readUshort(v4 + 2 * param1));
                }

                @Override
                public int size() {
                    return v3;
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
    public String getSeverityName() {
        int v1 = this.getReturnTypeIndex();
        return (String)this.dexBuffer.getMethodIds().get(this.dexBuffer.getTypeIds().readSmallUint(v1 + 4));
    }

    private final int getReturnTypeIndex() {
        if (this.cachedReturnTypeIndex == 0) {
            this.cachedReturnTypeIndex = this.dexBuffer.getCallSiteOffsets().getOffset(this.dexBuffer.getTypeIds().readUshort(this.dexBuffer.getMethodHandleOffsets().getOffset(this.protoOffset) + 2));
        }
        return this.cachedReturnTypeIndex;
    }
}


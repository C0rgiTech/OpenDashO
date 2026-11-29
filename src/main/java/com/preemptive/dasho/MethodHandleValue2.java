package com.preemptive.dasho;

import com.preemptive.dasho.BaseMethodHandleReference;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.DexMethodReference;
import com.preemptive.dasho.DexReference;
import com.preemptive.dasho.MessageException;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PooledNameEntry;

public class MethodHandleValue2
extends BaseMethodHandleReference {
    @NonNull
    public final DexFileReader dexFile;
    public final int typeOffset;
    public final int baseOffset;

    public MethodHandleValue2(DexFileReader param1, int param2) {
        this.dexFile = param1;
        this.typeOffset = param2;
        this.baseOffset = param1.getClassDefOffsets().getOffset(param2);
    }

    @Override
    public int getMethodHandleType() {
        return this.dexFile.getTypeIds().readUshort(this.baseOffset + 0);
    }

    @Override
    @NonNull
    public DexReference getMemberReference() {
        int v1 = this.dexFile.getTypeIds().readUshort(this.baseOffset + 4);
        switch (this.getMethodHandleType()) {
            case 0: 
            case 1: 
            case 2: 
            case 3: {
                return new PooledNameEntry(this.dexFile, v1);
            }
            default: {
                throw new MessageException("Invalid method handle type: %d", this.getMethodHandleType());
            }
            case 4: 
            case 5: 
            case 6: 
            case 7: 
            case 8: 
        }
        return new DexMethodReference(this.dexFile, v1);
    }
}


package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.android.dex.instructions.AbstractIntSet;
import com.preemptive.dasho.android.dex.DexBuffer2;
import com.preemptive.dasho.annotations.NonNull;
import java.util.Set;

public class AnnotationInfo
extends SortedContentItem {
    @NonNull
    public final DexFileReader classPool;
    public final int annotationIndex;
    public final int typeIndex;
    private final int elementIndex;

    public AnnotationInfo(@NonNull DexFileReader param1, int param2) {
        this.classPool = param1;
        DexInstructionReader<? extends DexBuffer2> v3 = param1.getProtoIds().sliceAt(param2);
        this.annotationIndex = v3.readStringIndex();
        this.typeIndex = v3.readShort();
        this.elementIndex = v3.readByte();
    }

    @Override
    public int getAnnotationIndex() {
        return this.annotationIndex;
    }

    @Override
    @NonNull
    public String getTypeDescriptor() {
        return (String)this.classPool.getMethodIds().get(this.typeIndex);
    }

    @NonNull
    public Set<? extends PooledTypeEntry> getElementValues() {
        DexInstructionReader<? extends DexBuffer2> v1 = this.classPool.getProtoIds().sliceAt(this.elementIndex);
        int v2 = v1.readShort();
        return new AbstractIntSet<PooledTypeEntry>(this.classPool.getProtoIds(), v1.readByte(), v2){

            @NonNull
            public PooledTypeEntry getElementAt(@NonNull DexInstructionReader param1, int param2) {
                return new PooledTypeEntry(AnnotationInfo.this.classPool, param1);
            }
        };
    }
}

package com.preemptive.dasho;

import com.preemptive.dasho.AbstractConstraint;
import com.preemptive.dasho.DebugPosition;
import com.preemptive.dasho.DexBuffer2;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.DexInstructionReader;
import com.preemptive.dasho.IndexOnlyNameRef;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.SequentialSliceList;
import com.preemptive.dasho.StackMapTypeInfo;
import java.util.List;

public class DexTryBlock
extends AbstractConstraint<DebugPosition> {
    @NonNull
    public final DexFileReader codeBuffer;
    private final int startOffset;
    private final int handlersOffset;

    public DexTryBlock(@NonNull DexFileReader param1, int param2, int param3) {
        this.codeBuffer = param1;
        this.startOffset = param2;
        this.handlersOffset = param3;
    }

    @Override
    public int getStartAddress() {
        return this.codeBuffer.getProtoIds().readSmallUint(this.startOffset + 0);
    }

    @Override
    public int getInstructionCount() {
        return this.codeBuffer.getProtoIds().readUshort(this.startOffset + 4);
    }

    @Override
    @NonNull
    public List<? extends DebugPosition> getHandlers() {
        DexInstructionReader<? extends DexBuffer2> v1 = this.codeBuffer.getProtoIds().sliceAt(this.handlersOffset + this.codeBuffer.getProtoIds().readUshort(this.startOffset + 6));
        int v2 = v1.readUnsignedByte();
        if (v2 > 0) {
            return new SequentialSliceList<StackMapTypeInfo>(this.codeBuffer.getProtoIds(), v1.readByte(), v2){

                @Override
                @NonNull
                public StackMapTypeInfo get(@NonNull DexInstructionReader param1, int param2) {
                    return new StackMapTypeInfo(DexTryBlock.this.codeBuffer, param1);
                }
            };
        }
        final int v3 = -1 * v2 + 1;
        return new SequentialSliceList<DebugPosition>(this.codeBuffer.getProtoIds(), v1.readByte(), v3){

            @Override
            @NonNull
            public DebugPosition get(@NonNull DexInstructionReader param1, int param2) {
                if (param2 == v3 - 1) {
                    return new IndexOnlyNameRef(param1);
                }
                return new StackMapTypeInfo(DexTryBlock.this.codeBuffer, param1);
            }
        };
    }
}


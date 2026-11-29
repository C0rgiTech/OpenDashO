package com.preemptive.dasho;

import com.preemptive.dasho.AbstractObjectElement;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.DexInstructionReader;
import com.preemptive.dasho.EncodedValueReader;
import com.preemptive.dasho.ListValue;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PriorityValue;
import com.preemptive.dasho.SequentialSliceList;
import java.util.List;

public class RepeatedEntryMessage
extends AbstractObjectElement
implements ListValue {
    @NonNull
    public final DexFileReader constantPool;
    private final int entryCount;
    private final int startOffset;

    public RepeatedEntryMessage(@NonNull DexFileReader param1, @NonNull DexInstructionReader param2) {
        this.constantPool = param1;
        this.entryCount = param2.readShort();
        this.startOffset = param2.readByte();
        RepeatedEntryMessage.skipEntry(param2, this.entryCount);
    }

    public static void skipEntries(@NonNull DexInstructionReader param0) {
        int v1 = param0.readShort();
        RepeatedEntryMessage.skipEntry(param0, v1);
    }

    private static void skipEntry(@NonNull DexInstructionReader param0, int param1) {
        int v2 = 0;
        while (v2 < param1) {
            EncodedValueReader.skipEncodedValue(param0);
            ++v2;
        }
    }

    @Override
    @NonNull
    public List<? extends PriorityValue> getEntries() {
        return new SequentialSliceList<PriorityValue>(this.constantPool.getProtoIds(), this.startOffset, this.entryCount){

            @NonNull
            public PriorityValue get(@NonNull DexInstructionReader param1, int param2) {
                return EncodedValueReader.readEncodedValue(RepeatedEntryMessage.this.constantPool, param1);
            }
        };
    }
}


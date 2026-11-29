package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.support.collections.AbstractIndexedList;
import com.preemptive.dasho.android.dex.DexFileReader;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.Opcode;
import com.preemptive.dasho.android.dex.SectionSpan;
import java.util.List;

public class LookupSwitchInstruction
extends BaseInstruction
implements ItemSection {
    public final int pairCount;

    public LookupSwitchInstruction(@NonNull DexFileReader param1, int param2) {
        super(param1, Opcode.PACKED_SWITCH_PAYLOAD, param2);
        this.pairCount = param1.getProtoIds().readUshort(param2 + 2);
    }

    @Override
    @NonNull
    public List<? extends SectionSpan> getItems() {
        final int v1 = this.location.getProtoIds().readInt(this.offset + 4);
        return new AbstractIndexedList<SectionSpan>(){

            @NonNull
            public SectionSpan getValue(final int param1) {
                return new SectionSpan(){

                    @Override
                    public int getLabelIndex() {
                        return v1 + param1;
                    }

                    @Override
                    public int getColumnOffset() {
                        return LookupSwitchInstruction.this.location.getProtoIds().readInt(LookupSwitchInstruction.this.offset + 8 + (param1 << 2));
                    }
                };
            }

            @Override
            public int size() {
                return LookupSwitchInstruction.this.pairCount;
            }
        };
    }

    @Override
    public int getSize() {
        return 4 + (this.pairCount << 1);
    }
}

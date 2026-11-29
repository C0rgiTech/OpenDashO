package com.preemptive.dasho;

import com.preemptive.dasho.AbstractIndexedList;
import com.preemptive.dasho.BaseInstruction;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;
import com.preemptive.dasho.SectionSpan;
import com.preemptive.dasho.SwitchPayloadInstruction;
import java.util.List;

public class TableSwitchInstruction
extends BaseInstruction
implements SwitchPayloadInstruction {
    public final int pairCount;

    public TableSwitchInstruction(@NonNull DexFileReader param1, int param2) {
        super(param1, Opcode.SPARSE_SWITCH_PAYLOAD, param2);
        this.pairCount = param1.getProtoIds().readUshort(param2 + 2);
    }

    @Override
    @NonNull
    public List<? extends SectionSpan> getItems() {
        return new AbstractIndexedList<SectionSpan>(){

            @Override
            @NonNull
            public SectionSpan getValue(final int param1) {
                return new SectionSpan(){

                    @Override
                    public int getLabelIndex() {
                        return TableSwitchInstruction.this.location.getProtoIds().readInt(TableSwitchInstruction.this.offset + 4 + (param1 << 2));
                    }

                    @Override
                    public int getColumnOffset() {
                        return TableSwitchInstruction.this.location.getProtoIds().readInt(TableSwitchInstruction.this.offset + 4 + (TableSwitchInstruction.this.pairCount << 2) + (param1 << 2));
                    }
                };
            }

            @Override
            public int size() {
                return TableSwitchInstruction.this.pairCount;
            }
        };
    }

    @Override
    public int getSize() {
        return 2 + (this.pairCount << 2);
    }
}

